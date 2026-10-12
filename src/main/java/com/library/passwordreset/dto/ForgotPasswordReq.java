package com.library.passwordreset.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordReq {
    @NotBlank(message = "Email is required")
    private String email;
}