package com.snippets.code_snippet_manager.service;

import com.snippets.code_snippet_manager.model.*;
import com.snippets.code_snippet_manager.model.enums.AccessLevel;
import com.snippets.code_snippet_manager.payload.request.SnippetRequest;
import com.snippets.code_snippet_manager.payload.response.SnippetResponse;
import com.snippets.code_snippet_manager.payload.response.SnippetVersionResponse;
import com.snippets.code_snippet_manager.payload.response.TagResponse;
import com.snippets.code_snippet_manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SnippetService {

    private final SnippetRepository snippetRepository;
    private final SnippetVersionRepository versionRepository;
    private final TagService tagService;
    private final UserRepository userRepository;

    public SnippetService(SnippetRepository snippetRepository,
                          SnippetVersionRepository versionRepository,
                          TagService tagService,
                          UserRepository userRepository) {
        this.snippetRepository = snippetRepository;
        this.versionRepository = versionRepository;
        this.tagService = tagService;
        this.userRepository = userRepository;
    }

    @Transactional
    public SnippetResponse create(SnippetRequest request, User owner) {
        Snippet snippet = new Snippet();
        snippet.setTitle(request.getTitle());
        snippet.setCode(request.getCode());
        snippet.setLanguage(request.getLanguage());
        snippet.setDescription(request.getDescription());
        snippet.setPublic(request.isPublic());
        snippet.setOwner(owner);
        snippet.setTags(tagService.findOrCreateByNames(request.getTagNames()));
        snippet = snippetRepository.save(snippet);

        SnippetVersion initialVersion = createVersion(snippet, request.getCode(), request.getLanguage(),
                request.getCommitMessage(), 1);
        snippet.setCurrentVersion(initialVersion);
        snippet.getVersions().add(initialVersion);
        snippet.setCode(request.getCode());
        snippet.setLanguage(request.getLanguage());
        snippet = snippetRepository.save(snippet);
        return toResponse(snippet);
    }

    @Transactional
    public SnippetResponse update(Long id, SnippetRequest request, User currentUser) {
        Snippet snippet = snippetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + id));

        if (!canEdit(snippet, currentUser)) {
            throw new RuntimeException("Forbidden: no edit access");
        }

        snippet.setTitle(request.getTitle());
        snippet.setDescription(request.getDescription());
        snippet.setPublic(request.isPublic());
        snippet.setTags(tagService.findOrCreateByNames(request.getTagNames()));

        SnippetVersion current = snippet.getCurrentVersion();
        boolean contentChanged = current == null ||
                !Objects.equals(current.getCode(), request.getCode()) ||
                !Objects.equals(current.getLanguage(), request.getLanguage());

        if (contentChanged) {
            int nextVersion = (current == null ? 0 : current.getVersionNumber()) + 1;
            SnippetVersion newVersion = createVersion(snippet, request.getCode(), request.getLanguage(),
                    request.getCommitMessage(), nextVersion);
            snippet.getVersions().add(0, newVersion);
            snippet.setCurrentVersion(newVersion);
            snippet.setCode(request.getCode());
            snippet.setLanguage(request.getLanguage());
        }

        snippet = snippetRepository.save(snippet);
        return toResponse(snippet);
    }

    private SnippetVersion createVersion(Snippet snippet, String code, String language,
                                         String commitMessage, int versionNumber) {
        SnippetVersion v = new SnippetVersion();
        v.setSnippet(snippet);
        v.setCode(code);
        v.setLanguage(language != null ? language : "plaintext");
        v.setVersionNumber(versionNumber);
        v.setCommitMessage(commitMessage);
        return versionRepository.save(v);
    }

    @Transactional(readOnly = true)
    public Optional<SnippetResponse> getById(Long id, User currentUser) {
        return snippetRepository.findById(id)
                .filter(s -> hasAccess(s, currentUser))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<SnippetResponse> getMySnippets(User user) {
        return snippetRepository.findByOwner_Id(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SnippetResponse> getSharedWithMe(User user) {
        return snippetRepository.findByPermissions_User_Id(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SnippetResponse> getPublicSnippets() {
        return snippetRepository.findByIsPublicTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SnippetVersionResponse> getVersions(Long snippetId, User currentUser) {
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + snippetId));
        if (!hasAccess(snippet, currentUser)) {
            throw new RuntimeException("Forbidden: no access to snippet");
        }
        return versionRepository.findBySnippetIdOrderByCreatedAtDesc(snippetId).stream()
                .map(this::toVersionResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<SnippetVersionResponse> getVersion(Long snippetId, Long versionId, User currentUser) {
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + snippetId));
        if (!hasAccess(snippet, currentUser)) {
            throw new RuntimeException("Forbidden: no access to snippet");
        }
        return versionRepository.findById(versionId)
                .filter(v -> v.getSnippet().getId().equals(snippetId))
                .map(this::toVersionResponse);
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        Snippet snippet = snippetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + id));
        if (!snippet.getOwner().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Forbidden: not the owner");
        }
        snippetRepository.delete(snippet);
    }

    private boolean hasAccess(Snippet snippet, User user) {
        if (snippet.isPublic()) return true;
        if (snippet.getOwner().getId().equals(user.getId())) return true;
        return snippet.getPermissions().stream()
                .anyMatch(p -> p.getUser().getId().equals(user.getId()));
    }

    private boolean canEdit(Snippet snippet, User user) {
        if (snippet.getOwner().getId().equals(user.getId())) return true;
        return snippet.getPermissions().stream()
                .anyMatch(p -> p.getUser().getId().equals(user.getId())
                        && p.getAccessLevel() == AccessLevel.WRITE);
    }

    private SnippetResponse toResponse(Snippet s) {
        Set<TagResponse> tagResponses = s.getTags().stream()
                .map(t -> new TagResponse(t.getId(), t.getName()))
                .collect(Collectors.toSet());
        Set<Long> sharedIds = s.getPermissions().stream()
                .map(p -> p.getUser().getId())
                .collect(Collectors.toSet());

        String code = s.getCode();
        String language = s.getLanguage();
        if (s.getCurrentVersion() != null) {
            code = s.getCurrentVersion().getCode();
            language = s.getCurrentVersion().getLanguage();
        }

        return new SnippetResponse(
                s.getId(),
                s.getTitle(),
                code,
                language,
                s.getDescription(),
                s.isPublic(),
                s.getOwner().getId(),
                s.getOwner().getUsername(),
                s.getCreatedAt(),
                s.getUpdatedAt(),
                tagResponses,
                sharedIds,
                s.getCurrentVersion() != null ? s.getCurrentVersion().getId() : null
        );
    }

    private SnippetVersionResponse toVersionResponse(SnippetVersion v) {
        return new SnippetVersionResponse(
                v.getId(),
                v.getCode(),
                v.getLanguage(),
                v.getVersionNumber(),
                v.getCommitMessage(),
                v.getCreatedAt()
        );
    }
}
