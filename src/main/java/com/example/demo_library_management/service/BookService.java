package com.example.demo_library_management.service;

import com.example.demo_library_management.models.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {

    void createBook(Book book);

    void updateBook(Long idBook, Book book);

    void deleteBook(Long idBook);

    Book getDetailBook(Long idBook);

    // keyword / idCategory = null thì bỏ qua điều kiện đó
    Page<Book> search(String keyword, Long idCategory, Pageable pageable);
}
