package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.PasswordResetCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetCodeRepository extends JpaRepository<PasswordResetCode, Long> {
    
    Optional<PasswordResetCode> findByLoginIdAndEmailAndCodeHashAndExpiredAtAfterAndVerifiedAtIsNull(
        String loginId, String email, String codeHash, LocalDateTime now
    );
    
    Optional<PasswordResetCode> findTopByLoginIdAndEmailAndVerifiedAtIsNotNullOrderByVerifiedAtDesc(
        String loginId, String email
    );
}

