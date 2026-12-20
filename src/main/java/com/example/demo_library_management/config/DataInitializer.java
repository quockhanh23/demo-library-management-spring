package com.example.demo_library_management.config;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.Role;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

// Khi khởi động, nếu không còn admin nào đang hoạt động thì tạo (hoặc khôi phục) tài khoản admin mặc định
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (memberRepository.existsByRoleAndStatus(Role.ADMIN, MemberStatus.ACTIVE)) {
            return;
        }
        String email = adminEmail.trim().toLowerCase();
        Member admin = memberRepository.findByEmail(email).orElse(new Member());
        if (admin.getId() == null) {
            admin.setName("Admin");
            admin.setCreatedAt(new Date());
        } else {
            admin.setPasswordChangedAt(new Date());
        }
        admin.setEmail(email);
        String password = adminPassword;
        if (password == null || password.isBlank()) {
            // Không cấu hình mật khẩu: sinh ngẫu nhiên và in ra log để đăng nhập lần đầu
            password = UUID.randomUUID().toString().substring(0, 12);
            log.warn("Chưa đặt ADMIN_PASSWORD, mật khẩu admin vừa tạo: {}", password);
        }
        admin.setPassword(passwordEncoder.encode(password));
        admin.setStatus(MemberStatus.ACTIVE);
        admin.setRole(Role.ADMIN);
        memberRepository.save(admin);
        log.info("Đã tạo / khôi phục tài khoản admin mặc định: {}", email);
    }
}
