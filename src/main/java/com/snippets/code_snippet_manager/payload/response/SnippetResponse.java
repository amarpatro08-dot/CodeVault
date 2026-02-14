package com.snippets.code_snippet_manager.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SnippetResponse {
    private Long id;
    private String title;
    private String code;
    private String language;
    private String description;
    private boolean isPublic;
    private Long ownerId;
    private String ownerUsername;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<TagResponse> tags;
    private Set<Long> sharedWithUserIds;
    private Long currentVersionId;
}