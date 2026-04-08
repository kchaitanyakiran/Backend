package com.agrilink.backend.repository;

import com.agrilink.backend.domain.Initiative;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InitiativeRepository extends JpaRepository<Initiative, Long> {
    List<Initiative> findByTitleContainingIgnoreCaseOrStatusContainingIgnoreCase(String title, String status);
}
