package com.example.demo_library_management.repository;

import com.example.demo_library_management.models.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Page<Book> findAll(Pageable pageable);

    // Tìm theo tên sách / tác giả và lọc theo thể loại (tham số null thì bỏ qua điều kiện đó)
    @Query("select b from Book b where (:idCategory is null or b.idCategory = :idCategory) "
            + "and (:keyword is null or lower(b.title) like lower(concat('%', :keyword, '%')) "
            + "or lower(b.author) like lower(concat('%', :keyword, '%')))")
    Page<Book> search(@Param("keyword") String keyword, @Param("idCategory") Long idCategory, Pageable pageable);

    // Khóa dòng sách khi mượn để 2 người không mượn cùng 1 cuốn cùng lúc
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    boolean existsByIdCategory(Long idCategory);
}
