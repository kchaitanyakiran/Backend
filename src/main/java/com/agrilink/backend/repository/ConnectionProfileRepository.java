package com.agrilink.backend.repository;

import com.agrilink.backend.domain.ConnectionProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConnectionProfileRepository extends JpaRepository<ConnectionProfile, Long> {
    long countByCategoryIgnoreCase(String category);
    List<ConnectionProfile> findByNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCase(String name, String specialty);
}
