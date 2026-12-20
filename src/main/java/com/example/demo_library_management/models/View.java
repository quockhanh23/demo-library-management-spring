package com.example.demo_library_management.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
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
// Index cho truy vấn đếm lượt xem và kiểm tra xem trùng
@Table(indexes = {
        @Index(name = "idx_view_book_member", columnList = "id_book, id_member, created_at"),
        @Index(name = "idx_view_book_ip", columnList = "id_book, ip_address, created_at")
})
public class View {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_book")
    private Long idBook;
    @Column(name = "id_member")
    private Long idMember;
    // IP người xem (dùng để không đếm trùng khi chưa đăng nhập)
    @JsonIgnore
    @Column(name = "ip_address")
    private String ipAddress;
    @Column(name = "created_at")
    private Date createdAt;
}
