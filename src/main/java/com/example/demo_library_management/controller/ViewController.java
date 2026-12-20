package com.example.demo_library_management.controller;

import com.example.demo_library_management.common.PageUtils;
import com.example.demo_library_management.service.ViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/views")
@RequiredArgsConstructor
public class ViewController {

    private final ViewService viewService;

    // Admin xem lịch sử lượt xem
    @GetMapping("/get-all-views")
    public ResponseEntity<?> getAllView(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(viewService.findAll(PageUtils.of(page, size)), HttpStatus.OK);
    }

    // Số lượt xem của 1 sách
    @GetMapping("/count")
    public ResponseEntity<?> countByBook(@RequestParam Long idBook) {
        return new ResponseEntity<>(Map.of("idBook", idBook, "views", viewService.countByIdBook(idBook)), HttpStatus.OK);
    }
}
