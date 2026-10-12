package com.library.staff.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StaffCreateReq {
    @NotBlank(message = "Name is required")
    private String name;
    private String email;
    private String phone;
    @NotBlank(message = "Initial password is required")
    private String password;
    @NotNull(message = "Branch ID is required")
    private Long branchId;
}