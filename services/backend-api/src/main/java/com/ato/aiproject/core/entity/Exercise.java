package com.ato.aiproject.core.entity;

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
    private Integer priceMileage;  // null이면 자동 해금
    
    @Column(name = "ai_model_id")
    private Long aiModelId;  // AI 모델 ID
    
    @Column(name = "sample_video_url", nullable = false, length = 100)
    private String sampleVideoUrl;
    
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
        STAND,  // 서서
        SIT,    // 앉아서
        LIE     // 누워서
    }
}
