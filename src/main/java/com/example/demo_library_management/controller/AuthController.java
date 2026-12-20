package com.example.demo_library_management.controller;

import com.example.demo_library_management.dto.LoginRequest;
import com.example.demo_library_management.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MemberService memberService;

    // Đăng nhập bằng email + mật khẩu, trả về JWT token
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return new ResponseEntity<>(memberService.login(request.getEmail(), request.getPassword()), HttpStatus.OK);
    }
}
