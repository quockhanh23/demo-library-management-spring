package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.Role;
import com.example.demo_library_management.common.TransactionStatus;
import com.example.demo_library_management.constant.Constants;
import com.example.demo_library_management.dto.LoginResponse;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.exeption.NotFoundException;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.repository.EvaluateRepository;
import com.example.demo_library_management.repository.MemberRepository;
import com.example.demo_library_management.repository.TransactionRepository;
import com.example.demo_library_management.repository.ViewRepository;
import com.example.demo_library_management.security.JwtService;
import com.example.demo_library_management.security.SecurityUtils;
import com.example.demo_library_management.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;
    private final EvaluateRepository evaluateRepository;
    private final ViewRepository viewRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public void createMember(Member member) {
        checkName(member.getName());
        String email = normalizeEmail(member.getEmail());
        checkEmail(email);
        if (memberRepository.existsByEmail(email)) {
            throw new BadRequestException("Email đã được sử dụng");
        }
        checkNewPassword(member.getPassword(), member.getConfirmPassword());
        member.setId(null);
        member.setEmail(email);
        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setCreatedAt(new Date());
        member.setStatus(MemberStatus.ACTIVE);
        member.setRole(Role.MEMBER); // tự đăng ký luôn là MEMBER
        member.setPasswordChangedAt(null);
        memberRepository.save(member);
    }

    @Override
    @Transactional
    public Member updateMember(Long idMember, Member member) {
        Member oldMember = findById(idMember);
        checkName(member.getName());
        String email = normalizeEmail(member.getEmail());
        checkEmail(email);
        if (!email.equals(normalizeEmail(oldMember.getEmail())) && memberRepository.existsByEmail(email)) {
            throw new BadRequestException("Email đã được sử dụng");
        }
        oldMember.setName(member.getName().trim());
        oldMember.setEmail(email);
        oldMember.setPhoneNumber(member.getPhoneNumber());
        oldMember.setAvatar(member.getAvatar());
        oldMember.setUpdatedAt(new Date());
        return memberRepository.save(oldMember);
    }

    @Override
    public Member findById(Long idMember) {
        return memberRepository.findById(idMember)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " thành viên id = " + idMember));
    }

    @Override
    public Page<Member> findAll(Pageable pageable) {
        return memberRepository.findAll(pageable);
    }

    // Xóa member kèm lịch sử mượn, đánh giá, lượt xem của member đó
    @Override
    @Transactional
    public void deleteMember(Long idMember) {
        Member member = findById(idMember);
        if (SecurityUtils.roleOf(member) == Role.ADMIN) {
            throw new BadRequestException("Không thể xóa tài khoản admin");
        }
        if (transactionRepository.existsByMemberIdAndStatus(idMember, TransactionStatus.PROGRESS)) {
            throw new BadRequestException("Thành viên đang mượn sách, không thể xóa");
        }
        transactionRepository.deleteAllByMemberId(idMember);
        evaluateRepository.deleteAllByIdMember(idMember);
        viewRepository.deleteAllByIdMember(idMember);
        memberRepository.delete(member);
    }

    @Override
    public LoginResponse login(String email, String password) {
        Member member = email == null ? null : memberRepository.findByEmail(normalizeEmail(email)).orElse(null);
        if (member == null || password == null || !passwordEncoder.matches(password, member.getPassword())) {
            throw new BadRequestException("Email hoặc mật khẩu không đúng");
        }
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BadRequestException("Tài khoản đang bị khóa");
        }
        return toLoginResponse(member);
    }

    @Override
    public LoginResponse changePassword(Long idMember, String oldPassword, String newPassword, String confirmPassword) {
        Member member = findById(idMember);
        if (oldPassword == null || !passwordEncoder.matches(oldPassword, member.getPassword())) {
            throw new BadRequestException("Mật khẩu cũ không đúng");
        }
        checkNewPassword(newPassword, confirmPassword);
        member.setPassword(passwordEncoder.encode(newPassword));
        member.setPasswordChangedAt(new Date());
        member.setUpdatedAt(new Date());
        memberRepository.save(member);
        return toLoginResponse(member);
    }

    private LoginResponse toLoginResponse(Member member) {
        String token = jwtService.generateToken(member);
        return new LoginResponse(token, member.getId(), member.getName(), SecurityUtils.roleOf(member).name());
    }

    // Email lưu chữ thường, bỏ khoảng trắng 2 đầu
    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private void checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Họ tên không được để trống");
        }
    }

    private void checkEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email không được để trống");
        }
        if (!email.matches(EMAIL_REGEX)) {
            throw new BadRequestException("Email không đúng định dạng");
        }
    }

    private void checkNewPassword(String password, String confirmPassword) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new BadRequestException("Mật khẩu phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự");
        }
        if (!password.equals(confirmPassword)) {
            throw new BadRequestException("Mật khẩu xác nhận không khớp");
        }
    }
}
