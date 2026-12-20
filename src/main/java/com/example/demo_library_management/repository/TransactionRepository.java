package com.example.demo_library_management.repository;

import com.example.demo_library_management.common.TransactionStatus;
import com.example.demo_library_management.models.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findAll(Pageable pageable);

    // Khóa phiếu mượn khi trả / hủy / xóa để 2 request cùng lúc không xử lý 1 phiếu 2 lần
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transaction t where t.id = :id")
    Optional<Transaction> findByIdForUpdate(@Param("id") Long id);

    Page<Transaction> findAllByMemberId(Long memberId, Pageable pageable);

    boolean existsByBookIdAndStatus(Long bookId, TransactionStatus status);

    boolean existsByMemberIdAndStatus(Long memberId, TransactionStatus status);

    @Modifying
    @Query("delete from Transaction t where t.bookId = :bookId")
    void deleteAllByBookId(@Param("bookId") Long bookId);

    @Modifying
    @Query("delete from Transaction t where t.memberId = :memberId")
    void deleteAllByMemberId(@Param("memberId") Long memberId);
}
