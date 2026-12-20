package com.example.demo_library_management.controller;

import com.example.demo_library_management.common.PageUtils;
import com.example.demo_library_management.models.PageBook;
import com.example.demo_library_management.service.PageBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/page-books")
@RequiredArgsConstructor
public class PageBookController {

    private final PageBookService pageBookService;

    @GetMapping("/get-all-page-books")
    public ResponseEntity<Object> getAllPages(@RequestParam Long idBook,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        // Trang sách hiển thị theo số trang tăng dần
        Page<PageBook> pageBooks = pageBookService.findAllPageBookByIdBook(idBook,
                PageUtils.of(page, size, Sort.by("numberOfPages").ascending()));
        return new ResponseEntity<>(pageBooks, HttpStatus.OK);
    }

    @GetMapping("/get-one")
    public ResponseEntity<Object> getDetailPageBook(@RequestParam Long idPageBook) {
        PageBook pageBook = pageBookService.findById(idPageBook);
        return new ResponseEntity<>(pageBook, HttpStatus.OK);
    }

    @PostMapping("/add-new-page-books")
    public ResponseEntity<Object> addNewPageBook(@RequestBody PageBook pageBook) {
        pageBookService.createPageBook(pageBook);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/update-page-books")
    public ResponseEntity<Object> updatePageBooks(@RequestBody List<PageBook> pageBooks) {
        pageBookService.updatePageBooks(pageBooks);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Object> deletePageBook(@RequestParam Long idPageBook) {
        pageBookService.deletePageBook(idPageBook);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
