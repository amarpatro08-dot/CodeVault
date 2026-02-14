package com.snippets.code_snippet_manager.payload.request;

import com.snippets.code_snippet_manager.model.enums.AccessLevel;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareRequest {
    @NotNull
    private Long userId;
    @NotNull
    private AccessLevel accessLevel;
}
