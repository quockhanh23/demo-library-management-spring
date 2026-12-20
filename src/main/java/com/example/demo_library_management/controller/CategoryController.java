package com.example.demo_library_management.controller;

import com.example.demo_library_management.models.Category;
import com.example.demo_library_management.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/get-all")
    public ResponseEntity<?> getAll() {
        return new ResponseEntity<>(categoryService.findAll(), HttpStatus.OK);
    }

    @GetMapping("/get-one")
    public ResponseEntity<?> getOne(@RequestParam Long idCategory) {
        return new ResponseEntity<>(categoryService.findById(idCategory), HttpStatus.OK);
    }

    @PostMapping("/add-new")
    public ResponseEntity<?> addNew(@RequestBody Category category) {
        categoryService.createCategory(category);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(@RequestParam Long idCategory, @RequestBody Category category) {
        categoryService.updateCategory(idCategory, category);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestParam Long idCategory) {
        categoryService.deleteCategory(idCategory);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
