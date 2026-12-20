package com.example.demo_library_management.service;

import com.example.demo_library_management.models.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    void createTransaction(Transaction transaction);

    Transaction updateTransaction(Long idTransaction, Transaction transaction);

    Transaction findById(Long idTransaction);

    void deleteHardTransaction(Long idTransaction);

    Page<Transaction> findAll(Pageable pageable);

    Page<Transaction> findAllByMemberId(Long memberId, Pageable pageable);
}
