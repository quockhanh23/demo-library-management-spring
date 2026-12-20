package com.example.demo_library_management.controller;

import com.example.demo_library_management.common.PageUtils;
import com.example.demo_library_management.models.Evaluate;
import com.example.demo_library_management.security.SecurityUtils;
import com.example.demo_library_management.service.EvaluateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evaluates")
@RequiredArgsConstructor
public class EvaluateController {

    private final EvaluateService evaluateService;

    // Admin xem toàn bộ đánh giá
    @GetMapping("/get-all-evaluates")
    public ResponseEntity<?> getAllEvaluate(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(evaluateService.findAll(PageUtils.of(page, size)), HttpStatus.OK);
    }

    @GetMapping("/get-by-book")
    public ResponseEntity<?> getByBook(@RequestParam Long idBook,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(evaluateService.findAllByIdBook(idBook, PageUtils.of(page, size)), HttpStatus.OK);
    }

    // Đánh giá của người đang đăng nhập cho 1 sách (chưa đánh giá thì body rỗng)
    @GetMapping("/my-evaluate")
    public ResponseEntity<?> getMyEvaluate(@RequestParam Long idBook) {
        Long idMember = SecurityUtils.currentMember().getId();
        return new ResponseEntity<>(evaluateService.findMyEvaluate(idBook, idMember), HttpStatus.OK);
    }

    // Điểm trung bình và số lượt đánh giá của 1 sách
    @GetMapping("/summary")
    public ResponseEntity<?> getSummary(@RequestParam Long idBook) {
        return new ResponseEntity<>(evaluateService.getSummary(idBook), HttpStatus.OK);
    }

    // Member đang đăng nhập đánh giá sách (body: idBook, evaluateLevel)
    @PostMapping("/add-new")
    public ResponseEntity<?> addNew(@RequestBody Evaluate evaluate) {
        Long idMember = SecurityUtils.currentMember().getId();
        Evaluate result = evaluateService.evaluateBook(idMember, evaluate.getIdBook(), evaluate.getEvaluateLevel());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // Chỉ người viết đánh giá hoặc admin được xóa
    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestParam Long idEvaluate) {
        Evaluate evaluate = evaluateService.findById(idEvaluate);
        SecurityUtils.checkSelfOrAdmin(evaluate.getIdMember());
        evaluateService.deleteEvaluate(idEvaluate);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
