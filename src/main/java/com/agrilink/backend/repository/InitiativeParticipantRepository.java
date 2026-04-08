package com.agrilink.backend.repository;

import com.agrilink.backend.domain.InitiativeParticipant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InitiativeParticipantRepository extends JpaRepository<InitiativeParticipant, Long> {
    List<InitiativeParticipant> findByInitiative_IdOrderByJoinedAtDesc(Long initiativeId);
    List<InitiativeParticipant> findTop4ByOrderByJoinedAtDesc();
    long countByInitiative_Id(Long initiativeId);
    boolean existsByInitiative_IdAndUser_Id(Long initiativeId, Long userId);
}
