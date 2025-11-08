package com.ato.aiproject.core.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delete_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeleteLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Column(name = "deleted_table", nullable = false, length = 64)
    private String deletedTable;

    @Column(name = "deleted_id", nullable = false)
    private Long deletedId;

    @Column(name = "deleted_at", nullable = false)
    private LocalDateTime deletedAt;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;
}

