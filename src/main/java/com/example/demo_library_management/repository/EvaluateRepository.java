package com.example.demo_library_management.repository;

import com.example.demo_library_management.models.Evaluate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EvaluateRepository extends JpaRepository<Evaluate, Long> {

    Page<Evaluate> findAllByIdBook(Long idBook, Pageable pageable);

    Optional<Evaluate> findByIdBookAndIdMember(Long idBook, Long idMember);

    // Điểm trung bình và số lượt đánh giá trong 1 truy vấn
    @Query("select avg(e.evaluateLevel) as average, count(e) as total from Evaluate e where e.idBook = :idBook")
    EvaluateStats getStats(@Param("idBook") Long idBook);

    @Modifying
    @Query("delete from Evaluate e where e.idBook = :idBook")
    void deleteAllByIdBook(@Param("idBook") Long idBook);

    @Modifying
    @Query("delete from Evaluate e where e.idMember = :idMember")
    void deleteAllByIdMember(@Param("idMember") Long idMember);

    interface EvaluateStats {
        Double getAverage();

        Long getTotal();
    }
}
