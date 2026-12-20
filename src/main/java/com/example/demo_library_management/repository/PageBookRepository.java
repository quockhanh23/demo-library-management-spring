package com.example.demo_library_management.repository;

import com.example.demo_library_management.models.PageBook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PageBookRepository extends JpaRepository<PageBook, Long> {

    Page<PageBook> findAllPageBookByIdBook(Long idBook, Pageable pageable);

    @Modifying
    @Query("delete from PageBook p where p.idBook = :idBook")
    void deleteAllByIdBook(@Param("idBook") Long idBook);
}
