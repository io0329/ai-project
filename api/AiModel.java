package com.ato.project.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@Table(name = "AI_MODELS")
public class AiModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String exerciseName;

    @Column(nullable = false)
    private String version;

    private Double accuracy;
    private Double loss;
    private Double f1Macro;

    private String h5Path;
    private String tflitePath;
    private String plotPath;

    private boolean isActive = false; // 기본값은 비활성

    @CreationTimestamp
    private LocalDateTime createdAt;
}