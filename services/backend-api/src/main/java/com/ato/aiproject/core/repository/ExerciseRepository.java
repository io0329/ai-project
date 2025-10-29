package com.ato.aiproject.core.repository;

import com.ato.aiproject.core.entity.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional; // Optional 임포트 추가
import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    // 마일리지로 구매 가능한 운동 목록 조회 (priceMileage가 null이 아닌 것)
    List<Exercise> findByPriceMileageIsNotNullOrderByPriceMileageAsc();

    // 페이징으로 마일리지 상점 조회
    Page<Exercise> findByPriceMileageIsNotNullOrderByPriceMileageAsc(Pageable pageable);

    // 카테고리별 운동 목록 조회
    List<Exercise> findByCategory(Exercise.ExerciseCategory category);
    /**
     * 운동 이름(name 컬럼)으로 Exercise 엔티티를 찾습니다.
     * AiTrainingService에서 사용합니다.
     * @param name 찾고자 하는 운동의 이름
     * @return Optional<Exercise>
     */
    Optional<Exercise> findByName(String name);


}
