package com.snippets.code_snippet_manager.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class SnippetRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String code;
    @NotBlank
    private String language;
    private String description;
    private boolean isPublic;
    private Set<String> tagNames; // For creating/updating tags
    private String commitMessage; // For initial commit message or update message
}