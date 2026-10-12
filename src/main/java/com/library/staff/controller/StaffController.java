package com.library.staff.controller;

import com.library.staff.dto.StaffCreateReq;
import com.library.staff.dto.StaffRes;
import com.library.staff.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    public ResponseEntity<StaffRes> createStaff(@Valid @RequestBody StaffCreateReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffService.createStaff(req));
    }

    @GetMapping
    public ResponseEntity<List<StaffRes>> listStaff() {
        return ResponseEntity.ok(staffService.getAllStaff());
    }
}