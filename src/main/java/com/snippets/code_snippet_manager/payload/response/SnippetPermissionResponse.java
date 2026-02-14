package com.snippets.code_snippet_manager.payload.response;

import com.snippets.code_snippet_manager.model.enums.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SnippetPermissionResponse {
    private Long id;
    private Long userId;
    private String username;
    private AccessLevel accessLevel;
}
