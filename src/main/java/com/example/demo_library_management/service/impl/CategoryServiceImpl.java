package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.constant.Constants;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.exeption.NotFoundException;
import com.example.demo_library_management.models.Category;
import com.example.demo_library_management.repository.BookRepository;
import com.example.demo_library_management.repository.CategoryRepository;
import com.example.demo_library_management.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Category findById(Long idCategory) {
        return categoryRepository.findById(idCategory)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " thể loại id = " + idCategory));
    }

    @Override
    public void createCategory(Category category) {
        checkType(category.getType());
        category.setId(null);
        categoryRepository.save(category);
    }

    @Override
    public void updateCategory(Long idCategory, Category category) {
        Category oldCategory = findById(idCategory);
        String type = category.getType();
        // Chỉ kiểm tra trùng khi đổi sang tên khác (không tính khác hoa/thường)
        if (type == null || !type.equalsIgnoreCase(oldCategory.getType())) {
            checkType(type);
        }
        oldCategory.setType(type);
        categoryRepository.save(oldCategory);
    }

    @Override
    public void deleteCategory(Long idCategory) {
        Category category = findById(idCategory);
        if (bookRepository.existsByIdCategory(idCategory)) {
            throw new BadRequestException("Thể loại đang có sách, không thể xóa");
        }
        categoryRepository.delete(category);
    }

    private void checkType(String type) {
        if (type == null || type.isBlank()) {
            throw new BadRequestException("Tên thể loại không được để trống");
        }
        if (categoryRepository.existsByType(type)) {
            throw new BadRequestException("Thể loại đã tồn tại");
        }
    }
}
