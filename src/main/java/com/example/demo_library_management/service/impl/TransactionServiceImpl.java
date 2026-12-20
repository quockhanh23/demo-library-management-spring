package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.TransactionStatus;
import com.example.demo_library_management.constant.Constants;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.exeption.NotFoundException;
import com.example.demo_library_management.models.Book;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.models.Transaction;
import com.example.demo_library_management.repository.BookRepository;
import com.example.demo_library_management.repository.TransactionRepository;
import com.example.demo_library_management.service.MemberService;
import com.example.demo_library_management.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final BookRepository bookRepository;
    private final MemberService memberService;

    @Override
    @Transactional
    public void createTransaction(Transaction transaction) {
        if (transaction.getMemberId() == null || transaction.getBookId() == null) {
            throw new BadRequestException("Thiếu memberId hoặc bookId");
        }
        Member member = memberService.findById(transaction.getMemberId());
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BadRequestException("Thành viên không ở trạng thái hoạt động");
        }
        // Khóa dòng sách đến hết giao dịch để 2 phiếu mượn cùng lúc không mượn trùng 1 cuốn
        Book book = bookRepository.findByIdForUpdate(transaction.getBookId())
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " sách id = " + transaction.getBookId()));
        if (!book.isAvailable()) {
            throw new BadRequestException("Sách đang được mượn");
        }
        book.setAvailable(false);
        book.setUpdatedAt(new Date());
        bookRepository.save(book);

        transaction.setId(null);
        transaction.setTransactionDate(new Date());
        transaction.setReturnDate(null);
        transaction.setCreatedAt(new Date());
        transaction.setStatus(TransactionStatus.PROGRESS);
        transactionRepository.save(transaction);
    }

    // Gửi returnDate -> trả sách (COMPLETED); gửi status = CANCELED -> hủy giao dịch
    @Override
    @Transactional
    public Transaction updateTransaction(Long idTransaction, Transaction transaction) {
        Transaction oldTransaction = findByIdForUpdate(idTransaction);
        if (oldTransaction.getStatus() != TransactionStatus.PROGRESS) {
            throw new BadRequestException("Giao dịch đã kết thúc, không thể cập nhật");
        }
        if (transaction.getReturnDate() != null) {
            checkReturnDate(oldTransaction.getTransactionDate(), transaction.getReturnDate());
            oldTransaction.setReturnDate(transaction.getReturnDate());
            oldTransaction.setStatus(TransactionStatus.COMPLETED);
            releaseBook(oldTransaction.getBookId());
        } else if (transaction.getStatus() == TransactionStatus.CANCELED) {
            oldTransaction.setStatus(TransactionStatus.CANCELED);
            releaseBook(oldTransaction.getBookId());
        } else {
            throw new BadRequestException("Chỉ hỗ trợ trả sách (gửi returnDate) hoặc hủy phiếu (status = CANCELED)");
        }
        oldTransaction.setUpdatedAt(new Date());
        return transactionRepository.save(oldTransaction);
    }

    @Override
    public Transaction findById(Long idTransaction) {
        return transactionRepository.findById(idTransaction)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " giao dịch id = " + idTransaction));
    }

    @Override
    @Transactional
    public void deleteHardTransaction(Long idTransaction) {
        Transaction transaction = findByIdForUpdate(idTransaction);
        if (transaction.getStatus() == TransactionStatus.PROGRESS) {
            releaseBook(transaction.getBookId());
        }
        transactionRepository.delete(transaction);
    }

    @Override
    public Page<Transaction> findAll(Pageable pageable) {
        return transactionRepository.findAll(pageable);
    }

    @Override
    public Page<Transaction> findAllByMemberId(Long memberId, Pageable pageable) {
        return transactionRepository.findAllByMemberId(memberId, pageable);
    }

    // Ngày trả (tính theo ngày) không được trước ngày mượn và không được sau hôm nay
    private void checkReturnDate(Date transactionDate, Date returnDate) {
        LocalDate returnDay = toLocalDate(returnDate);
        if (returnDay.isAfter(LocalDate.now(Constants.ZONE_ID))) {
            throw new BadRequestException("Ngày trả không được sau ngày hôm nay");
        }
        if (transactionDate != null && returnDay.isBefore(toLocalDate(transactionDate))) {
            throw new BadRequestException("Ngày trả không được trước ngày mượn");
        }
    }

    private LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(Constants.ZONE_ID).toLocalDate();
    }

    private Transaction findByIdForUpdate(Long idTransaction) {
        return transactionRepository.findByIdForUpdate(idTransaction)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " giao dịch id = " + idTransaction));
    }

    // Khóa dòng sách trước khi trả lại, tránh ghi đè trạng thái của phiếu mượn mới tạo cùng lúc
    private void releaseBook(Long bookId) {
        bookRepository.findByIdForUpdate(bookId).ifPresent(book -> {
            book.setAvailable(true);
            book.setUpdatedAt(new Date());
            bookRepository.save(book);
        });
    }
}
