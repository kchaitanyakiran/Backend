package com.agrilink.backend.repository;

import com.agrilink.backend.domain.DiscussionTopic;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscussionTopicRepository extends JpaRepository<DiscussionTopic, Long> {
    long countByStatusIgnoreCase(String status);
    List<DiscussionTopic> findByStatusIgnoreCase(String status);
}
