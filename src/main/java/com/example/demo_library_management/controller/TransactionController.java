package com.example.demo_library_management.controller;

import com.example.demo_library_management.common.PageUtils;
import com.example.demo_library_management.models.Transaction;
import com.example.demo_library_management.security.SecurityUtils;
import com.example.demo_library_management.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping("/get-all-transactions")
    public ResponseEntity<Object> getAllTransactions(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        Page<Transaction> transactions = transactionService.findAll(PageUtils.of(page, size));
        return new ResponseEntity<>(transactions, HttpStatus.OK);
    }

    // Lịch sử mượn sách của người đang đăng nhập
    @GetMapping("/my-transactions")
    public ResponseEntity<?> getMyTransactions(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        Long memberId = SecurityUtils.currentMember().getId();
        return new ResponseEntity<>(transactionService.findAllByMemberId(memberId, PageUtils.of(page, size)), HttpStatus.OK);
    }

    @GetMapping("/get-one")
    public ResponseEntity<Object> getDetailTransaction(@RequestParam Long transactionId) {
        Transaction transaction = transactionService.findById(transactionId);
        return new ResponseEntity<>(transaction, HttpStatus.OK);
    }

    @PostMapping("/add-new")
    public ResponseEntity<Object> addNewTransaction(@RequestBody Transaction transaction) {
        transactionService.createTransaction(transaction);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/update-transaction")
    public ResponseEntity<Object> updateTransaction(@RequestParam Long idTransaction, @RequestBody Transaction transaction) {
        Transaction transactionUpdate = transactionService.updateTransaction(idTransaction, transaction);
        return new ResponseEntity<>(transactionUpdate, HttpStatus.OK);
    }

    @DeleteMapping("/delete-hard")
    public ResponseEntity<Object> deleteHardTransaction(@RequestParam Long idTransaction) {
        transactionService.deleteHardTransaction(idTransaction);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
