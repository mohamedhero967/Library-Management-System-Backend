package com.library.staff.service;

import com.library.branch.entity.Branch;
import com.library.branch.repository.BranchRepository;
import com.library.common.entity.Role;
import com.library.staff.dto.StaffCreateReq;
import com.library.staff.dto.StaffRes;
import com.library.user.entity.User;
import com.library.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public StaffRes createStaff(StaffCreateReq req) {
        if ((req.getEmail() == null || req.getEmail().isBlank()) &&
                (req.getPhone() == null || req.getPhone().isBlank())) {
            throw new IllegalArgumentException("At least one contact identifier (email or phone) is required.");
        }
        if (req.getEmail() != null && userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email is already in use.");
        }
        if (req.getPhone() != null && userRepository.existsByPhone(req.getPhone())) {
            throw new IllegalArgumentException("Phone number is already in use.");
        }

        Branch branch = branchRepository.findById(req.getBranchId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found."));

        User staff = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.STAFF) // Forced to STAFF server-side
                .permissions(new HashSet<>()) // Empty permissions by default
                .branch(branch)
                .build();

        userRepository.save(staff);
        return StaffRes.fromEntity(staff);
    }

    public List<StaffRes> getAllStaff() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.STAFF)
                .map(StaffRes::fromEntity)
                .collect(Collectors.toList());
    }
}