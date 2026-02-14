package com.snippets.code_snippet_manager.service;

import com.snippets.code_snippet_manager.model.SnippetPermission;
import com.snippets.code_snippet_manager.model.User;
import com.snippets.code_snippet_manager.model.enums.AccessLevel;
import com.snippets.code_snippet_manager.payload.request.ShareRequest;
import com.snippets.code_snippet_manager.payload.response.SnippetPermissionResponse;
import com.snippets.code_snippet_manager.repository.SnippetPermissionRepository;
import com.snippets.code_snippet_manager.repository.SnippetRepository;
import com.snippets.code_snippet_manager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SnippetPermissionService {

    private final SnippetPermissionRepository permissionRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;

    public SnippetPermissionService(SnippetPermissionRepository permissionRepository,
                                    SnippetRepository snippetRepository,
                                    UserRepository userRepository) {
        this.permissionRepository = permissionRepository;
        this.snippetRepository = snippetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SnippetPermissionResponse share(Long snippetId, ShareRequest request, User owner) {
        var snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + snippetId));
        if (!snippet.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Forbidden: only owner can share");
        }
        User targetUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.getUserId()));
        if (targetUser.getId().equals(owner.getId())) {
            throw new RuntimeException("Cannot share with yourself");
        }

        SnippetPermission perm = permissionRepository.findBySnippetIdAndUserId(snippetId, request.getUserId())
                .orElse(new SnippetPermission());
        perm.setSnippet(snippet);
        perm.setUser(targetUser);
        perm.setAccessLevel(request.getAccessLevel());
        perm = permissionRepository.save(perm);
        snippet.getPermissions().add(perm);

        return new SnippetPermissionResponse(perm.getId(), targetUser.getId(),
                targetUser.getUsername(), perm.getAccessLevel());
    }

    @Transactional
    public void revoke(Long snippetId, Long userId, User owner) {
        var snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + snippetId));
        if (!snippet.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Forbidden: only owner can revoke");
        }
        permissionRepository.deleteBySnippetIdAndUserId(snippetId, userId);
    }

    @Transactional(readOnly = true)
    public List<SnippetPermissionResponse> listPermissions(Long snippetId, User owner) {
        var snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new RuntimeException("Snippet not found: " + snippetId));
        if (!snippet.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Forbidden: only owner can list permissions");
        }
        return permissionRepository.findBySnippetId(snippetId).stream()
                .map(p -> new SnippetPermissionResponse(p.getId(), p.getUser().getId(),
                        p.getUser().getUsername(), p.getAccessLevel()))
                .collect(Collectors.toList());
    }
}
