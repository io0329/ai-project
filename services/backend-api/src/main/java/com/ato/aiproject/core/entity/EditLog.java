package com.ato.aiproject.core.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "edit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "editor_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private EditorType editorType;

    @Column(name = "editor_id", nullable = false)
    private Long editorId;

    @Column(name = "action", nullable = false)
    @Enumerated(EnumType.STRING)
    private ActionType action;

    @Column(name = "edited_table", nullable = false, length = 64)
    private String editedTable;

    @Column(name = "edited_id", nullable = false)
    private Long editedId;

    @Column(name = "edited_column", length = 128)
    private String editedColumn;

    @Column(name = "before_value") // <-- 이 부분을 추가하세요
    private String beforeValue;

    @Column(name = "after_value", length = 255)
    private String afterValue;

    @Column(name = "edited_at", nullable = false)
    private LocalDateTime editedAt;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    public enum EditorType {
        USER, ADMIN, SYSTEM
    }

    public enum ActionType {
        INSERT, UPDATE
    }
}
