package com.library.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthRes {
    private String token;
    private Long userId;
    private String role;
}