package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.Challenge;
import com.ato.aiproject.core.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {
    
    // 특정 사용자의 특정 날짜 챌린지 조회
    Optional<Challenge> findByUserAndChallengeDate(User user, LocalDate challengeDate);
}

