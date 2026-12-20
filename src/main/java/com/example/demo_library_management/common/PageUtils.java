package com.example.demo_library_management.common;

import com.example.demo_library_management.exeption.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PageUtils {

    public static final int MAX_SIZE = 100;

    // Mặc định: mới nhất lên đầu
    public static Pageable of(int page, int size) {
        return of(page, size, Sort.by("createdAt").descending());
    }

    public static Pageable of(int page, int size, Sort sort) {
        if (page < 0 || size < 1 || size > MAX_SIZE) {
            throw new BadRequestException("page phải >= 0 và size phải trong khoảng 1 - " + MAX_SIZE);
        }
        return PageRequest.of(page, size, sort);
    }
}
