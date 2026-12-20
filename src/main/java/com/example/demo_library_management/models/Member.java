package com.example.demo_library_management.models;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import org.hibernate.annotations.DynamicUpdate;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
// Chỉ ghi các cột thực sự thay đổi, tránh ghi đè dữ liệu của request khác
@DynamicUpdate
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    // Chỉ nhận vào, không bao giờ trả ra trong response
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    // Chỉ dùng để kiểm tra khi đăng ký, không lưu DB
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String confirmPassword;
    private String email;
    private String phoneNumber;
    private MemberStatus status;
    @Enumerated(EnumType.STRING)
    private Role role;
    private Date createdAt;
    private Date updatedAt;
    private String avatar;
    // Lần đổi mật khẩu gần nhất: token tạo trước thời điểm này không còn hiệu lực
    @JsonIgnore
    private Date passwordChangedAt;
}
