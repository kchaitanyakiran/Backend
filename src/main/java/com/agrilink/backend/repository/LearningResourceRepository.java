package com.agrilink.backend.repository;

import com.agrilink.backend.domain.LearningResource;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {
    long countByTypeIgnoreCase(String type);
    long countByStatusIgnoreCase(String status);
    List<LearningResource> findByTitleContainingIgnoreCaseOrTopicContainingIgnoreCase(String title, String topic);
    List<LearningResource> findByAuthorNameIgnoreCase(String authorName);
    List<LearningResource> findByStatusIgnoreCase(String status);
}
