package com.ato.aiproject.core.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "exercise_sets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseSet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_exercise_id", nullable = false)
    private UserExercise userExercise;
    
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;
    
    @Column(name = "total_duration_sec", nullable = false)
    private Integer totalDurationSec;
    
    @Column(name = "total_count", nullable = false)
    private Integer totalCount;
    
    @Column(name = "avg_accuracy", nullable = false, precision = 5, scale = 2)
    private BigDecimal avgAccuracy;
    
    @Column(name = "video_path", length = 255)
    private String videoPath;
}
