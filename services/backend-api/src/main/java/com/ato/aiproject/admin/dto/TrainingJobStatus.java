package com.ato.aiproject.admin.dto; // 패키지 경로 확인

import java.time.LocalDateTime;

public class TrainingJobStatus {
    private String jobId;
    private String exerciseName;
    private String version;
    private String status; // 예: PENDING, RUNNING, COMPLETED, FAILED
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String errorMessage;

    // 기본 생성자
    public TrainingJobStatus() {}

    // 필수 필드 생성자 (작업 시작 시)
    public TrainingJobStatus(String jobId, String exerciseName, String version) {
        this.jobId = jobId;
        this.exerciseName = exerciseName;
        this.version = version;
        this.status = "PENDING"; // 초기 상태
        this.createdAt = LocalDateTime.now();
    }

    // --- Getter & Setter ---
    // (Lombok @Getter @Setter를 사용하거나 직접 추가)

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}