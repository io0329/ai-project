package com.ato.aiproject.core.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // [추가]
import com.ato.aiproject.core.entity.AiModel;
// [수정] JsonIdentityInfo, ObjectIdGenerators 임포트 삭제
import com.fasterxml.jackson.annotation.JsonIgnore; // [추가]
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // [이 줄을 추가]
// [수정] @JsonIdentityInfo 제거
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ExerciseCategory category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "price_mileage")
    private Integer priceMileage;

    @Column(name = "sample_video_url", nullable = false, length = 100)
    private String sampleVideoUrl;

    // [수정] @JsonIgnore 추가 (JSON 변환 시 이 필드를 무시)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ai_model_id")
    private AiModel aiModel;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ExerciseCategory {
        STAND,
        SIT,
        LIE
    }
}