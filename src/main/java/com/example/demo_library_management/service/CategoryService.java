package com.example.demo_library_management.service;

import com.example.demo_library_management.models.Category;

import java.util.List;

public interface CategoryService {

    List<Category> findAll();

    Category findById(Long idCategory);

    void createCategory(Category category);

    void updateCategory(Long idCategory, Category category);

    void deleteCategory(Long idCategory);
}
