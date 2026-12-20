package com.example.demo_library_management.models;

import com.example.demo_library_management.common.TransactionStatus;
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
@Table(indexes = {
        @Index(name = "idx_transaction_member", columnList = "member_id"),
        @Index(name = "idx_transaction_book_status", columnList = "book_id, status")
})
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "member_id")
    private Long memberId;
    @Column(name = "book_id")
    private Long bookId;
    private Date transactionDate;
    private Date returnDate;
    private Date createdAt;
    private Date updatedAt;
    private TransactionStatus status;
}
