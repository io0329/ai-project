package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.FindIdCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface FindIdCodeRepository extends JpaRepository<FindIdCode, Long> {
    
    Optional<FindIdCode> findByEmailAndCodeHashAndExpiredAtAfterAndVerifiedAtIsNull(
        String email, String codeHash, LocalDateTime now
    );
    
    Optional<FindIdCode> findTopByEmailOrderByCreatedAtDesc(String email);
}

