package com.example.demo_library_management.service;

import com.example.demo_library_management.dto.LoginResponse;
import com.example.demo_library_management.models.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberService {

    void createMember(Member member);

    Member updateMember(Long idMember, Member member);

    Member findById(Long idMember);

    Page<Member> findAll(Pageable pageable);

    void deleteMember(Long idMember);

    LoginResponse login(String email, String password);

    // Đổi mật khẩu xong trả về token mới (token cũ không dùng được nữa)
    LoginResponse changePassword(Long idMember, String oldPassword, String newPassword, String confirmPassword);
}
