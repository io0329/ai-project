package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.AuthCode;
import com.ato.aiproject.core.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AuthCodeRepository extends JpaRepository<AuthCode, Long> {
    
    Optional<AuthCode> findByUserAndCodeHashAndExpiredAtAfterAndVerifiedAtIsNull(
        User user, String codeHash, LocalDateTime now
    );
    
    Optional<AuthCode> findTopByUserOrderByCreatedAtDesc(User user);
}


