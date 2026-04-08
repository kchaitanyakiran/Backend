package com.agrilink.backend.repository;

import com.agrilink.backend.domain.ExpertQuery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpertQueryRepository extends JpaRepository<ExpertQuery, Long> {
    long countByStatusIgnoreCase(String status);
}
