package com.example.demo_library_management.repository;

import com.example.demo_library_management.common.MemberStatus;
import com.example.demo_library_management.common.Role;
import com.example.demo_library_management.models.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Page<Member> findAll(Pageable pageable);

    Optional<Member> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRoleAndStatus(Role role, MemberStatus status);
}
