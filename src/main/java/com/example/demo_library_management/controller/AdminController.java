package com.example.demo_library_management.controller;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.PageUtils;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.service.AdminService;
import com.example.demo_library_management.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admins")
@RequiredArgsConstructor
public class AdminController {

    private final MemberService memberService;
    private final AdminService adminService;

    @GetMapping("/get-all-members")
    public ResponseEntity<?> getAllMembers(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        Page<Member> members = memberService.findAll(PageUtils.of(page, size));
        return new ResponseEntity<>(members, HttpStatus.OK);
    }

    @PutMapping("/change-status")
    public ResponseEntity<?> changeStatusMember(@RequestParam Long idMember, @RequestParam MemberStatus status) {
        adminService.upDateStatusMember(idMember, status);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
