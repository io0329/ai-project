package com.ato.aiproject.core.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // [추가]
// [수정] JsonIdentityInfo, ObjectIdGenerators 임포트 삭제
import com.fasterxml.jackson.annotation.JsonIgnore; // [추가]
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@Table(name = "ai_models")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // [이 줄을 추가]
// [수정] @JsonIdentityInfo 제거
public class AiModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // [수정] @JsonIgnore 추가 (JSON 변환 시 이 필드를 무시)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    // AIManagerPage.jsx는 이 필드를 사용하므로 JSON에 포함됩니다.
    @Column(name = "exercise_name", nullable = false)
    private String exerciseName;

    // ... (이하 모든 필드 동일) ...
    @Column(nullable = false)
    private String version;

    private Double accuracy;
    private Double loss;

    @Column(name = "f1_macro")
    private Double f1Macro;

    @Column(name = "h5_path")
    private String h5Path;

    @Column(name = "tflite_path")
    private String tflitePath;

    @Column(name = "plot_path")
    private String plotPath;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}