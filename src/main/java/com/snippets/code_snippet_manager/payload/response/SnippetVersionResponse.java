package com.snippets.code_snippet_manager.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SnippetVersionResponse {
    private Long id;
    private String code;
    private String language;
    private Integer versionNumber;
    private String commitMessage;
    private LocalDateTime createdAt;
}