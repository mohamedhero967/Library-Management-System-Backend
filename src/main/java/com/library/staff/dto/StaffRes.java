package com.library.staff.dto;

import com.library.user.entity.User;
import lombok.Builder;
import lombok.Data;
import java.util.Set;

@Data
@Builder
public class StaffRes {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private Long branchId;
    private Set<String> permissions;

    public static StaffRes fromEntity(User user) {
        return StaffRes.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .branchId(user.getBranch() != null ? user.getBranch().getId() : null)
                .permissions(user.getPermissions())
                .build();
    }
}