package com.ato.project.repository;

import com.ato.project.model.AiModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; // List 임포트 추가

public interface AiModelRepository extends JpaRepository<AiModel, Long> {

    /**
     * 특정 운동 이름에 해당하는 모든 AI 모델을 조회합니다.
     * 모델 활성화 시, 같은 운동의 다른 모델들을 비활성화하기 위해 필요합니다.
     * @param exerciseName 조회할 운동 이름
     * @return 해당 운동 이름의 모든 모델 리스트
     */
    List<AiModel> findByExerciseName(String exerciseName);
}