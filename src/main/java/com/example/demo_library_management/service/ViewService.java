package com.example.demo_library_management.service;

import com.example.demo_library_management.models.View;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ViewService {

    void recordView(Long idBook, Long idMember, String ipAddress);

    long countByIdBook(Long idBook);

    Page<View> findAll(Pageable pageable);
}
