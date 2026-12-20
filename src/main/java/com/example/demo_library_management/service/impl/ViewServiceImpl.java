package com.example.demo_library_management.service.impl;

import com.example.demo_library_management.models.View;
import com.example.demo_library_management.repository.ViewRepository;
import com.example.demo_library_management.service.ViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class ViewServiceImpl implements ViewService {

    // Cùng 1 người xem lại cùng 1 sách trong khoảng này thì không tính thêm lượt
    private static final long DUPLICATE_MINUTES = 30;

    private final ViewRepository viewRepository;

    // Đã đăng nhập: phân biệt theo member; chưa đăng nhập (idMember = null): phân biệt theo IP
    @Override
    public void recordView(Long idBook, Long idMember, String ipAddress) {
        Date since = new Date(System.currentTimeMillis() - DUPLICATE_MINUTES * 60 * 1000);
        boolean viewedRecently = idMember != null
                ? viewRepository.existsByIdBookAndIdMemberAndCreatedAtAfter(idBook, idMember, since)
                : viewRepository.existsByIdBookAndIdMemberIsNullAndIpAddressAndCreatedAtAfter(idBook, ipAddress, since);
        if (viewedRecently) {
            return;
        }
        View view = new View();
        view.setIdBook(idBook);
        view.setIdMember(idMember);
        view.setIpAddress(ipAddress);
        view.setCreatedAt(new Date());
        viewRepository.save(view);
    }

    @Override
    public long countByIdBook(Long idBook) {
        return viewRepository.countByIdBook(idBook);
    }

    @Override
    public Page<View> findAll(Pageable pageable) {
        return viewRepository.findAll(pageable);
    }
}
