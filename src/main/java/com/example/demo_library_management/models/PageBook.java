package com.example.demo_library_management.models;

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
@Table(indexes = @Index(name = "idx_page_book_book", columnList = "id_book"))
public class PageBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // TEXT: nội dung 1 trang sách dài hơn nhiều so với VARCHAR(255) mặc định
    @Column(columnDefinition = "TEXT")
    private String content;
    private int numberOfPages;
    @Column(name = "id_book")
    private Long idBook;
    private Date createdAt;
}
