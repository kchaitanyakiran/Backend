package com.agrilink.backend.repository;

import com.agrilink.backend.domain.Role;
import com.agrilink.backend.domain.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    long countByRole(Role role);
    List<UserAccount> findByRole(Role role);
}
