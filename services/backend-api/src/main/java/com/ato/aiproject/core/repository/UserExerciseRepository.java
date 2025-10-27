package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.Exercise;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserExerciseRepository extends JpaRepository<UserExercise, Long> {
    
    // 사용자가 특정 운동을 소유하고 있는지 확인
    Optional<UserExercise> findByUserAndExercise(User user, Exercise exercise);
    
    // 사용자가 특정 운동을 소유하고 있는지 여부만 확인
    boolean existsByUserAndExercise(User user, Exercise exercise);
    
    // 사용자의 모든 운동 조회
    List<UserExercise> findByUser(User user);
    
    // 사용자가 특정 운동 ID를 소유하고 있는지 조회
    @Query("SELECT ue FROM UserExercise ue WHERE ue.user = :user AND ue.exercise.id = :exerciseId")
    Optional<UserExercise> findByUserAndExerciseId(@Param("user") User user, @Param("exerciseId") Long exerciseId);
}
