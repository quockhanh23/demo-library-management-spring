package com.example.demo_library_management.service;

import com.example.demo_library_management.dto.EvaluateSummaryDTO;
import com.example.demo_library_management.models.Evaluate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EvaluateService {

    Evaluate evaluateBook(Long idMember, Long idBook, int evaluateLevel);

    Page<Evaluate> findAllByIdBook(Long idBook, Pageable pageable);

    Page<Evaluate> findAll(Pageable pageable);

    EvaluateSummaryDTO getSummary(Long idBook);

    Evaluate findById(Long idEvaluate);

    // Đánh giá của 1 member cho 1 sách, chưa đánh giá thì trả về null
    Evaluate findMyEvaluate(Long idBook, Long idMember);

    void deleteEvaluate(Long idEvaluate);
}
