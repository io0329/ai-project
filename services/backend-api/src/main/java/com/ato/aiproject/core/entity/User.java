package com.ato.aiproject.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "login_id", unique = true, nullable = false, length = 64)
    private String loginId;
    
    @Column(name = "password_hash", unique = true, nullable = false)
    private String passwordHash;
    
    @Column(name = "password_algo", nullable = false, length = 16)
    private String passwordAlgo;
    
    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;
    
    @Column(nullable = false, length = 64)
    private String nickname;
    
    @Column(length = 255)
    private String email;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    @Column(columnDefinition = "TINYINT(1)")
    private Integer sex; // 0=male, 1=female
    
    @Column(name = "balance_mileage", nullable = false)
    @Builder.Default
    private Integer balanceMileage = 0;
    
    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    @Builder.Default
    private Integer role = 1; // 1=사용, 0=정지
    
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
}
