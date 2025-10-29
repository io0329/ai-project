package com.ato.aiproject.core.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp; // Import for UpdateTimestamp
import java.time.LocalDateTime;

@Entity
@Getter @Setter
// Check if the actual table name is lowercase 'ai_models' as seen in logs
// If so, use @Table(name = "ai_models") instead
@Table(name = "ai_models")
public class AiModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Relationship with Exercise ---
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise; // Added the field declaration for the relationship

    // It's good practice to map this column explicitly, even if names match
    @Column(name = "exercise_name", nullable = false)
    private String exerciseName;

    @Column(nullable = false)
    private String version;

    // Assuming DB columns are 'accuracy' and 'loss'
    private Double accuracy;
    private Double loss;

    // Explicitly map f1Macro to f1macro column (as seen in DB image)
    @Column(name = "f1_macro")
    private Double f1Macro;

    // --- Explicit Column Mapping for File Paths ---
    @Column(name = "h5_path") // Maps to h5_path in DB
    private String h5Path;

    @Column(name = "tflite_path") // Maps to tflite_path in DB
    private String tflitePath;

    @Column(name = "plot_path") // Maps to plot_path in DB
    private String plotPath;

    // --- Other Fields ---
    @Column(name = "is_active", nullable = false) // Map to is_active in DB
    private boolean isActive = false; // Default is inactive

    @CreationTimestamp // Automatically set on creation
    @Column(name = "created_at", nullable = false, updatable = false) // Map to created_at
    private LocalDateTime createdAt;

    @UpdateTimestamp // Automatically set on update
    @Column(name = "updated_at", nullable = false) // Map to updated_at
    private LocalDateTime updatedAt; // Added updatedAt field

    // Lombok's @Getter and @Setter will automatically generate:
    // public Exercise getExercise() { return exercise; }
    // public void setExercise(Exercise exercise) { this.exercise = exercise; }
    // along with getters/setters for all other fields.
}