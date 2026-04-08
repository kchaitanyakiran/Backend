package com.agrilink.backend.repository;

import com.agrilink.backend.domain.ExpertSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpertSessionRepository extends JpaRepository<ExpertSession, Long> {
    long countByStatusIgnoreCase(String status);
}
