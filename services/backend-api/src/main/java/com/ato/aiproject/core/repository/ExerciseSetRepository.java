package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.ExerciseSet;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseSetRepository extends JpaRepository<ExerciseSet, Long> {
    
    // 특정 사용자의 모든 운동 기록 조회 (최신순)
    @Query("SELECT es FROM ExerciseSet es " +
           "JOIN es.userExercise ue " +
           "WHERE ue.user = :user " +
           "ORDER BY es.startedAt DESC")
    List<ExerciseSet> findByUserOrderByStartedAtDesc(@Param("user") User user);
    
    // 특정 사용자의 운동 기록 조회 (페이징, 최신순)
    @Query("SELECT es FROM ExerciseSet es " +
           "JOIN es.userExercise ue " +
           "WHERE ue.user = :user " +
           "ORDER BY es.startedAt DESC")
    Page<ExerciseSet> findByUserOrderByStartedAtDesc(@Param("user") User user, Pageable pageable);
    
    // 특정 사용자의 특정 운동 기록 조회 (최신순)
    @Query("SELECT es FROM ExerciseSet es " +
           "JOIN es.userExercise ue " +
           "WHERE ue.user = :user AND ue.exercise.id = :exerciseId " +
           "ORDER BY es.startedAt DESC")
    List<ExerciseSet> findByUserAndExerciseOrderByStartedAtDesc(@Param("user") User user, @Param("exerciseId") Long exerciseId);
    
    // 특정 사용자의 특정 운동 기록 조회 (페이징, 최신순)
    @Query("SELECT es FROM ExerciseSet es " +
           "JOIN es.userExercise ue " +
           "WHERE ue.user = :user AND ue.exercise.id = :exerciseId " +
           "ORDER BY es.startedAt DESC")
    Page<ExerciseSet> findByUserAndExerciseOrderByStartedAtDesc(@Param("user") User user, @Param("exerciseId") Long exerciseId, Pageable pageable);
    
    // 특정 UserExercise의 운동 기록 조회 (오래된 순 - 통계용)
    @Query("SELECT es FROM ExerciseSet es " +
           "WHERE es.userExercise = :userExercise " +
           "ORDER BY es.startedAt ASC")
    List<ExerciseSet> findByUserExerciseOrderByStartedAtAsc(@Param("userExercise") UserExercise userExercise);
    
    // 여러 UserExercise의 운동 기록 조회 (오래된 순 - 통계용)
    @Query("SELECT es FROM ExerciseSet es " +
           "WHERE es.userExercise.id IN :userExerciseIds " +
           "ORDER BY es.startedAt ASC")
    List<ExerciseSet> findByUserExerciseIdInOrderByStartedAtAsc(@Param("userExerciseIds") List<Long> userExerciseIds);
    
    // 특정 UserExercise의 특정 날짜 이후 운동 기록 조회 (오래된 순)
    @Query("SELECT es FROM ExerciseSet es " +
           "WHERE es.userExercise = :userExercise AND es.startedAt >= :startDate " +
           "ORDER BY es.startedAt ASC")
    List<ExerciseSet> findByUserExerciseAndStartedAtAfterOrderByStartedAtAsc(
            @Param("userExercise") UserExercise userExercise, 
            @Param("startDate") java.time.LocalDateTime startDate);
    
    // 여러 UserExercise의 특정 날짜 이후 운동 기록 조회 (오래된 순)
    @Query("SELECT es FROM ExerciseSet es " +
           "WHERE es.userExercise.id IN :userExerciseIds AND es.startedAt >= :startDate " +
           "ORDER BY es.startedAt ASC")
    List<ExerciseSet> findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(
            @Param("userExerciseIds") List<Long> userExerciseIds, 
            @Param("startDate") java.time.LocalDateTime startDate);
}
