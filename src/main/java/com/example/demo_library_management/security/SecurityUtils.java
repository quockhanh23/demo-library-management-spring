package com.example.demo_library_management.security;

import com.example.demo_library_management.common.Role;
import com.example.demo_library_management.models.Member;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    // Member đang đăng nhập, null nếu chưa đăng nhập
    public static Member currentMember() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Member member) {
            return member;
        }
        return null;
    }

    // Member cũ chưa có role thì coi là MEMBER
    public static Role roleOf(Member member) {
        return member.getRole() == null ? Role.MEMBER : member.getRole();
    }

    public static boolean isAdmin() {
        Member member = currentMember();
        return member != null && roleOf(member) == Role.ADMIN;
    }

    // Chỉ chính chủ hoặc admin mới được thao tác
    public static void checkSelfOrAdmin(Long memberId) {
        Member member = currentMember();
        if (isAdmin() || (member != null && member.getId().equals(memberId))) {
            return;
        }
        throw new AccessDeniedException("Bạn không có quyền thực hiện thao tác này");
    }
}
