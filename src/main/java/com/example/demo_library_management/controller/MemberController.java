package com.example.demo_library_management.controller;

import com.example.demo_library_management.dto.ChangePasswordRequest;
import com.example.demo_library_management.dto.LoginResponse;
import com.example.demo_library_management.dto.MemberDTO;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.security.SecurityUtils;
import com.example.demo_library_management.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // Thông tin của người đang đăng nhập
    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        Member member = memberService.findById(SecurityUtils.currentMember().getId());
        return new ResponseEntity<>(toDTO(member), HttpStatus.OK);
    }

    // Member chỉ xem được chính mình, admin xem được tất cả
    @GetMapping("/get-one")
    public ResponseEntity<?> getDetailMember(@RequestParam Long memberId) {
        SecurityUtils.checkSelfOrAdmin(memberId);
        Member member = memberService.findById(memberId);
        return new ResponseEntity<>(toDTO(member), HttpStatus.OK);
    }

    // Đăng ký tài khoản (không cần đăng nhập)
    @PostMapping("/add-new-member")
    public ResponseEntity<?> addNewMember(@RequestBody Member member) {
        memberService.createMember(member);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/update-member")
    public ResponseEntity<?> updateMember(@RequestParam Long idMember, @RequestBody Member member) {
        SecurityUtils.checkSelfOrAdmin(idMember);
        Member updateMember = memberService.updateMember(idMember, member);
        return new ResponseEntity<>(toDTO(updateMember), HttpStatus.OK);
    }

    // Người đang đăng nhập đổi mật khẩu của mình, trả về token mới (token cũ hết hiệu lực)
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
        LoginResponse response = memberService.changePassword(SecurityUtils.currentMember().getId(),
                request.getOldPassword(), request.getNewPassword(), request.getConfirmPassword());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteMembers(@RequestParam Long idMember) {
        memberService.deleteMember(idMember);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    private MemberDTO toDTO(Member member) {
        MemberDTO memberDTO = new MemberDTO();
        BeanUtils.copyProperties(member, memberDTO);
        if (member.getStatus() != null) {
            memberDTO.setStatus(member.getStatus().name());
        }
        memberDTO.setRole(SecurityUtils.roleOf(member).name());
        return memberDTO;
    }
}
