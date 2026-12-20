package com.example.demo_library_management.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import org.hibernate.annotations.DynamicUpdate;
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
// Chỉ ghi các cột thực sự thay đổi, tránh ghi đè dữ liệu của request khác
@DynamicUpdate
@Table(indexes = @Index(name = "idx_book_category", columnList = "id_category"))
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String author;
    private String publisher;
    private int yearPublished;
    @Column(name = "is_available")
    private boolean available;
    @Column(name = "id_category")
    private Long idCategory;
    private Date createdAt;
    private Date updatedAt;
    private String coverPhoto;
}
