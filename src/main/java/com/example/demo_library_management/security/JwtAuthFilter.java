package com.example.demo_library_management.security;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.repository.MemberRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Không đánh dấu @Component: filter chỉ được đăng ký trong SecurityConfig
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final MemberRepository memberRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Claims claims = jwtService.parseToken(header.substring(7));
            if (claims != null) {
                // Member bị khóa, hoặc token tạo trước lần đổi mật khẩu gần nhất -> token không còn hiệu lực
                memberRepository.findById(Long.valueOf(claims.getSubject()))
                        .filter(member -> member.getStatus() == MemberStatus.ACTIVE)
                        .filter(member -> !isIssuedBeforePasswordChange(claims, member))
                        .ifPresent(member -> {
                            String role = "ROLE_" + SecurityUtils.roleOf(member).name();
                            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                    member, null, List.of(new SimpleGrantedAuthority(role)));
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            }
        }
        chain.doFilter(request, response);
    }

    // So sánh theo giây vì thời điểm tạo token (iat) chỉ lưu đến giây
    private boolean isIssuedBeforePasswordChange(Claims claims, Member member) {
        if (member.getPasswordChangedAt() == null || claims.getIssuedAt() == null) {
            return false;
        }
        return claims.getIssuedAt().getTime() / 1000 < member.getPasswordChangedAt().getTime() / 1000;
    }
}
