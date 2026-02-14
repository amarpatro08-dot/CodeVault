package com.snippets.code_snippet_manager.controller;

import com.snippets.code_snippet_manager.model.User;
import com.snippets.code_snippet_manager.payload.request.ShareRequest;
import com.snippets.code_snippet_manager.payload.request.SnippetRequest;
import com.snippets.code_snippet_manager.payload.response.SnippetPermissionResponse;
import com.snippets.code_snippet_manager.payload.response.SnippetResponse;
import com.snippets.code_snippet_manager.payload.response.SnippetVersionResponse;
import com.snippets.code_snippet_manager.service.SnippetPermissionService;
import com.snippets.code_snippet_manager.service.SnippetService;
import com.snippets.code_snippet_manager.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/snippets")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SnippetController {

    private final SnippetService snippetService;
    private final SnippetPermissionService permissionService;
    private final UserDetailsServiceImpl userDetailsService;

    public SnippetController(SnippetService snippetService,
                             SnippetPermissionService permissionService,
                             UserDetailsServiceImpl userDetailsService) {
        this.snippetService = snippetService;
        this.permissionService = permissionService;
        this.userDetailsService = userDetailsService;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDetailsService.loadUserEntityByUsername(username);
    }

    @PostMapping
    public ResponseEntity<SnippetResponse> create(@Valid @RequestBody SnippetRequest request) {
        SnippetResponse created = snippetService.create(request, getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SnippetResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody SnippetRequest request) {
        return snippetService.getById(id, getCurrentUser())
                .map(snippet -> ResponseEntity.ok(snippetService.update(id, request, getCurrentUser())))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SnippetResponse> getById(@PathVariable Long id) {
        return snippetService.getById(id, getCurrentUser())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/public")
    public ResponseEntity<List<SnippetResponse>> getPublicSnippets() {
        return ResponseEntity.ok(snippetService.getPublicSnippets());
    }

    @GetMapping("/my")
    public ResponseEntity<List<SnippetResponse>> getMySnippets() {
        return ResponseEntity.ok(snippetService.getMySnippets(getCurrentUser()));
    }

    @GetMapping("/shared")
    public ResponseEntity<List<SnippetResponse>> getSharedWithMe() {
        return ResponseEntity.ok(snippetService.getSharedWithMe(getCurrentUser()));
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<SnippetVersionResponse>> getVersions(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(snippetService.getVersions(id, getCurrentUser()));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/{id}/versions/{versionId}")
    public ResponseEntity<SnippetVersionResponse> getVersion(@PathVariable Long id,
                                                              @PathVariable Long versionId) {
        return snippetService.getVersion(id, versionId, getCurrentUser())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            snippetService.delete(id, getCurrentUser());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<SnippetPermissionResponse> share(@PathVariable Long id,
                                                           @Valid @RequestBody ShareRequest request) {
        try {
            return ResponseEntity.ok(permissionService.share(id, request, getCurrentUser()));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}/share/{userId}")
    public ResponseEntity<Void> revokeShare(@PathVariable Long id, @PathVariable Long userId) {
        try {
            permissionService.revoke(id, userId, getCurrentUser());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<SnippetPermissionResponse>> listPermissions(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(permissionService.listPermissions(id, getCurrentUser()));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
}
