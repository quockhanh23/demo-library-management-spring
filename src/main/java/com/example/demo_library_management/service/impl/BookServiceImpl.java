package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.common.TransactionStatus;
import com.example.demo_library_management.constant.Constants;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.exeption.NotFoundException;
import com.example.demo_library_management.models.Book;
import com.example.demo_library_management.repository.BookRepository;
import com.example.demo_library_management.repository.CategoryRepository;
import com.example.demo_library_management.repository.EvaluateRepository;
import com.example.demo_library_management.repository.PageBookRepository;
import com.example.demo_library_management.repository.TransactionRepository;
import com.example.demo_library_management.repository.ViewRepository;
import com.example.demo_library_management.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final PageBookRepository pageBookRepository;
    private final EvaluateRepository evaluateRepository;
    private final ViewRepository viewRepository;

    @Override
    public void createBook(Book book) {
        checkBook(book);
        book.setId(null);
        book.setAvailable(true);
        book.setCreatedAt(new Date());
        bookRepository.save(book);
    }

    @Override
    @Transactional
    public void updateBook(Long idBook, Book book) {
        Book detailBook = getDetailBook(idBook);
        checkBook(book);
        detailBook.setAuthor(book.getAuthor());
        detailBook.setPublisher(book.getPublisher());
        detailBook.setTitle(book.getTitle());
        detailBook.setYearPublished(book.getYearPublished());
        detailBook.setCoverPhoto(book.getCoverPhoto());
        detailBook.setIdCategory(book.getIdCategory());
        detailBook.setUpdatedAt(new Date());
        bookRepository.save(detailBook);
    }

    // Xóa sách kèm lịch sử mượn, các trang, đánh giá, lượt xem của sách đó
    @Override
    @Transactional
    public void deleteBook(Long idBook) {
        // Khóa dòng sách: phiếu mượn mới cho sách này phải chờ, không lọt vào giữa lúc kiểm tra và xóa
        Book book = bookRepository.findByIdForUpdate(idBook)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " sách id = " + idBook));
        if (transactionRepository.existsByBookIdAndStatus(idBook, TransactionStatus.PROGRESS)) {
            throw new BadRequestException("Sách đang được mượn, không thể xóa");
        }
        transactionRepository.deleteAllByBookId(idBook);
        pageBookRepository.deleteAllByIdBook(idBook);
        evaluateRepository.deleteAllByIdBook(idBook);
        viewRepository.deleteAllByIdBook(idBook);
        bookRepository.delete(book);
    }

    @Override
    public Book getDetailBook(Long idBook) {
        return bookRepository.findById(idBook)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " sách id = " + idBook));
    }

    @Override
    public Page<Book> search(String keyword, Long idCategory, Pageable pageable) {
        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }
        return bookRepository.search(keyword, idCategory, pageable);
    }

    // Tên sách bắt buộc; thể loại không bắt buộc nhưng nếu có thì phải tồn tại
    private void checkBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new BadRequestException("Tên sách không được để trống");
        }
        if (book.getIdCategory() != null && !categoryRepository.existsById(book.getIdCategory())) {
            throw new BadRequestException("Thể loại không tồn tại");
        }
    }
}
