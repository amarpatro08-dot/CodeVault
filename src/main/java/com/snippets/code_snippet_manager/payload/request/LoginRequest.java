package com.snippets.code_snippet_manager.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data // Lombok
public class LoginRequest {
    @NotBlank // Ensures the field is not null and not empty after trimming
    private String username;

    @NotBlank
    private String password;
}