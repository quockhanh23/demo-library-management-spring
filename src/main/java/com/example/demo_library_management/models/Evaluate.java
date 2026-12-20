package com.example.demo_library_management.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
// Mỗi member chỉ có 1 đánh giá cho 1 sách
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"id_book", "id_member"}))
public class Evaluate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_book")
    private Long idBook;
    @Column(name = "id_member")
    private Long idMember;
    private int evaluateLevel;
    private Date createdAt;
}
