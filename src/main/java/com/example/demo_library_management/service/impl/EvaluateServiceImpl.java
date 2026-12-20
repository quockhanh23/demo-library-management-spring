package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.constant.Constants;
import com.example.demo_library_management.dto.EvaluateSummaryDTO;
import com.example.demo_library_management.exeption.BadRequestException;
import com.example.demo_library_management.exeption.NotFoundException;
import com.example.demo_library_management.models.Evaluate;
import com.example.demo_library_management.repository.EvaluateRepository;
import com.example.demo_library_management.service.BookService;
import com.example.demo_library_management.service.EvaluateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class EvaluateServiceImpl implements EvaluateService {

    private final EvaluateRepository evaluateRepository;
    private final BookService bookService;

    // Mỗi member chỉ có 1 đánh giá cho 1 sách: đánh giá lại thì cập nhật điểm
    @Override
    public Evaluate evaluateBook(Long idMember, Long idBook, int evaluateLevel) {
        if (idBook == null) {
            throw new BadRequestException("Thiếu idBook");
        }
        if (evaluateLevel < 1 || evaluateLevel > 5) {
            throw new BadRequestException("Điểm đánh giá phải từ 1 đến 5");
        }
        bookService.getDetailBook(idBook);
        Evaluate evaluate = evaluateRepository.findByIdBookAndIdMember(idBook, idMember).orElse(null);
        if (evaluate == null) {
            evaluate = new Evaluate();
            evaluate.setIdBook(idBook);
            evaluate.setIdMember(idMember);
        }
        evaluate.setEvaluateLevel(evaluateLevel);
        evaluate.setCreatedAt(new Date());
        return evaluateRepository.save(evaluate);
    }

    @Override
    public Page<Evaluate> findAllByIdBook(Long idBook, Pageable pageable) {
        return evaluateRepository.findAllByIdBook(idBook, pageable);
    }

    @Override
    public Page<Evaluate> findAll(Pageable pageable) {
        return evaluateRepository.findAll(pageable);
    }

    @Override
    public EvaluateSummaryDTO getSummary(Long idBook) {
        bookService.getDetailBook(idBook);
        EvaluateRepository.EvaluateStats stats = evaluateRepository.getStats(idBook);
        // Làm tròn 1 chữ số thập phân, chưa có đánh giá thì = 0
        double avg = stats.getAverage() == null ? 0 : Math.round(stats.getAverage() * 10) / 10.0;
        return new EvaluateSummaryDTO(idBook, avg, stats.getTotal());
    }

    @Override
    public Evaluate findMyEvaluate(Long idBook, Long idMember) {
        return evaluateRepository.findByIdBookAndIdMember(idBook, idMember).orElse(null);
    }

    @Override
    public Evaluate findById(Long idEvaluate) {
        return evaluateRepository.findById(idEvaluate)
                .orElseThrow(() -> new NotFoundException(Constants.NOT_FOUND + " đánh giá id = " + idEvaluate));
    }

    @Override
    public void deleteEvaluate(Long idEvaluate) {
        evaluateRepository.delete(findById(idEvaluate));
    }
}
