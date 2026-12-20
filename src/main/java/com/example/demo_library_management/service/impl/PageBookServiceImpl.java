package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.constant.Constants;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.exeption.NotFoundException;
import com.example.demo_library_management.models.PageBook;
import com.example.demo_library_management.repository.BookRepository;
import com.example.demo_library_management.repository.PageBookRepository;
import com.example.demo_library_management.service.PageBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PageBookServiceImpl implements PageBookService {

    private final PageBookRepository pageBookRepository;
    private final BookRepository bookRepository;

    @Override
    public void createPageBook(PageBook pageBook) {
        if (pageBook.getIdBook() == null || !bookRepository.existsById(pageBook.getIdBook())) {
            throw new BadRequestException("idBook không hợp lệ");
        }
        pageBook.setId(null);
        pageBook.setCreatedAt(new Date());
        pageBookRepository.save(pageBook);
    }

    @Override
    @Transactional
    public void updatePageBooks(List<PageBook> pageBookList) {
        if (pageBookList.stream().anyMatch(p -> p == null || p.getId() == null)) {
            throw new BadRequestException("Thiếu id trang sách cần cập nhật");
        }
        // Lấy tất cả trang cần sửa bằng 1 truy vấn
        List<Long> ids = pageBookList.stream().map(PageBook::getId).toList();
        Map<Long, PageBook> oldPages = pageBookRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(PageBook::getId, Function.identity()));
        for (PageBook pageBook : pageBookList) {
            PageBook oldPageBook = oldPages.get(pageBook.getId());
            if (oldPageBook == null) {
                throw new NotFoundException(Constants.NOT_FOUND + " trang sách id = " + pageBook.getId());
            }
            oldPageBook.setContent(pageBook.getContent());
            oldPageBook.setNumberOfPages(pageBook.getNumberOfPages());
        }
        // Không cần gọi save(): Hibernate tự lưu thay đổi khi transaction kết thúc
    }

    @Override
    public Page<PageBook> findAllPageBookByIdBook(Long idBook, Pageable pageable) {
        return pageBookRepository.findAllPageBookByIdBook(idBook, pageable);
    }

    @Override
    public PageBook findById(Long idPageBook) {
        return pageBookRepository.findById(idPageBook)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " trang sách id = " + idPageBook));
    }

    @Override
    public void deletePageBook(Long idPageBook) {
        PageBook pageBook = findById(idPageBook);
        pageBookRepository.delete(pageBook);
    }
}
