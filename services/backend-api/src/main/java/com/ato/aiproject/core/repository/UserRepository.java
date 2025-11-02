package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByLoginId(String loginId);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByLoginId(String loginId);
    
    boolean existsByPasswordHash(String passwordHash);
    
    // 특정 기간 사이에 생성된 사용자 수 조회
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
