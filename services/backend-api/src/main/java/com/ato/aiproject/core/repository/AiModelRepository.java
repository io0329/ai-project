package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.AiModel;
import com.ato.aiproject.core.entity.Exercise; // ❗ Exercise 임포트 추가
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional; // findByExerciseName 사용 시 필요

@Repository
public interface AiModelRepository extends JpaRepository<AiModel, Long> {

    // AiTrainingService의 activateModel에서 exerciseName으로 찾을 때 사용 (기존 코드)
    List<AiModel> findByExerciseName(String exerciseName);

    // ❗ --- [ 이 메서드를 추가하세요 ] --- ❗
    /**
     * 특정 Exercise 객체에 속하는 모든 AiModel 목록을 조회합니다.
     * AiTrainingService의 activateModel에서 사용됩니다.
     * @param exercise 조회할 Exercise 엔티티
     * @return 해당 Exercise에 속하는 AiModel 리스트
     */
    List<AiModel> findByExercise(Exercise exercise);
    // ❗ --- [ 추가 끝 ] --- ❗

    // (필요하다면 다른 메서드들...)

}