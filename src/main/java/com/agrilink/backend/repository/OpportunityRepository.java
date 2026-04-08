package com.agrilink.backend.repository;

import com.agrilink.backend.domain.Opportunity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category);
}
