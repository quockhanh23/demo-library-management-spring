package com.example.demo_library_management.config;

import com.example.demo_library_management.exeption.ErrorMessage;
import com.example.demo_library_management.repository.MemberRepository;
import com.example.demo_library_management.security.JwtAuthFilter;
import com.example.demo_library_management.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.RequestPath;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final MemberRepository memberRepository;
    private final ObjectMapper objectMapper;
    private final ApplicationContext applicationContext;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Ai cũng gọi được: đăng nhập, đăng ký, xem/tìm sách, thể loại, đánh giá, lượt xem
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/members/add-new-member").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/books/get-all-books", "/api/books/get-one",
                                "/api/categories/get-all", "/api/categories/get-one",
                                "/api/evaluates/get-by-book", "/api/evaluates/summary",
                                "/api/views/count").permitAll()
                        // Member đăng nhập xem lịch sử mượn của mình
                        .requestMatchers(HttpMethod.GET, "/api/transactions/my-transactions").authenticated()
                        // Chỉ admin
                        .requestMatchers("/api/admins/**", "/api/transactions/**",
                                "/api/books/**", "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers("/api/members/delete",
                                "/api/evaluates/get-all-evaluates", "/api/views/get-all-views").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/page-books/**").authenticated()
                        .requestMatchers("/api/page-books/**").hasRole("ADMIN")
                        // Còn lại: chỉ cần đăng nhập
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> {
                            if (hasHandler(req)) {
                                writeError(req, res, 401, "Bạn cần đăng nhập");
                            } else {
                                writeError(req, res, 404, "Không tìm thấy đường dẫn");
                            }
                        })
                        .accessDeniedHandler((req, res, ex) -> writeError(req, res, 403, "Bạn không có quyền truy cập")))
                .addFilterBefore(new JwtAuthFilter(jwtService, memberRepository), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // Kiểm tra URL có controller nào xử lý không (để trả 404 cho URL sai thay vì 401)
    private boolean hasHandler(HttpServletRequest request) {
        RequestPath previousPath = (RequestPath) request.getAttribute(ServletRequestPathUtils.PATH_ATTRIBUTE);
        try {
            ServletRequestPathUtils.parseAndCache(request);
            HandlerMapping mapping = applicationContext.getBean("requestMappingHandlerMapping", HandlerMapping.class);
            return mapping.getHandler(request) != null;
        } catch (Exception e) {
            return true; // đúng URL nhưng sai method,... vẫn coi là có đường dẫn
        } finally {
            ServletRequestPathUtils.setParsedRequestPath(previousPath, request);
        }
    }

    // Trả lỗi 401/403/404 cùng định dạng JSON với ControllerExceptionHandler
    private void writeError(HttpServletRequest request, HttpServletResponse response, int status, String msg) throws IOException {
        ErrorMessage message = new ErrorMessage();
        message.setStatusCode(status);
        message.setMessage(msg);
        message.setDescription("uri=" + request.getRequestURI());
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(message));
    }
}
