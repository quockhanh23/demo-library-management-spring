package com.example.demo_library_management.controller;

import com.example.demo_library_management.common.PageUtils;
import com.example.demo_library_management.models.Book;
import com.example.demo_library_management.models.Member;
import com.example.demo_library_management.security.SecurityUtils;
import com.example.demo_library_management.service.BookService;
import com.example.demo_library_management.service.ViewService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final ViewService viewService;

    // Tìm theo tên sách / tác giả (keyword) và lọc theo thể loại (idCategory), cả hai đều không bắt buộc
    @GetMapping("/get-all-books")
    public ResponseEntity<?> getAll(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long idCategory,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        Page<Book> books = bookService.search(keyword, idCategory, PageUtils.of(page, size));
        return new ResponseEntity<>(books, HttpStatus.OK);
    }

    // Xem chi tiết sách thì ghi lượt xem (không đếm trùng trong thời gian ngắn)
    @GetMapping("/get-one")
    public ResponseEntity<?> getOneBook(@RequestParam Long bookId, HttpServletRequest request) {
        Book book = bookService.getDetailBook(bookId);
        Member member = SecurityUtils.currentMember();
        viewService.recordView(bookId, member == null ? null : member.getId(), request.getRemoteAddr());
        return new ResponseEntity<>(book, HttpStatus.OK);
    }

    @PostMapping("/add-new-book")
    public ResponseEntity<?> addNewBook(@RequestBody Book book) {
        bookService.createBook(book);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/update-book")
    public ResponseEntity<?> updateBook(@RequestParam Long bookId, @RequestBody Book book) {
        bookService.updateBook(bookId, book);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteBook(@RequestParam Long bookId) {
        bookService.deleteBook(bookId);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
