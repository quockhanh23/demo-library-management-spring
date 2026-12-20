package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.Role;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.repository.MemberRepository;
import com.example.demo_library_management.security.SecurityUtils;
import com.example.demo_library_management.service.AdminService;
import com.example.demo_library_management.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final MemberService memberService;

    private final MemberRepository memberRepository;

    @Transactional
    public void upDateStatusMember(Long idMember, MemberStatus status) {
        Member member = memberService.findById(idMember);
        // Không cho khóa admin, tránh trường hợp hệ thống không còn admin nào
        if (SecurityUtils.roleOf(member) == Role.ADMIN) {
            throw new BadRequestException("Không thể thay đổi trạng thái tài khoản admin");
        }
        member.setStatus(status);
        member.setUpdatedAt(new Date());
        memberRepository.save(member);
    }
}
