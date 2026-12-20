package com.example.demo_library_management.repository;

import com.example.demo_library_management.models.View;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface ViewRepository extends JpaRepository<View, Long> {

    long countByIdBook(Long idBook);

    boolean existsByIdBookAndIdMemberAndCreatedAtAfter(Long idBook, Long idMember, Date since);

    boolean existsByIdBookAndIdMemberIsNullAndIpAddressAndCreatedAtAfter(Long idBook, String ipAddress, Date since);

    // Xóa bằng 1 câu lệnh DELETE (không load từng dòng lên rồi mới xóa)
    @Modifying
    @Query("delete from View v where v.idBook = :idBook")
    void deleteAllByIdBook(@Param("idBook") Long idBook);

    @Modifying
    @Query("delete from View v where v.idMember = :idMember")
    void deleteAllByIdMember(@Param("idMember") Long idMember);
}
