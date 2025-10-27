package com.ato.aiproject.core.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "challenges")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "challenge_date", nullable = false)
    private LocalDate challengeDate;

    @Column(name = "achieved_attendance", nullable = false)
    private Boolean achievedAttendance = false;

    @Column(name = "achieved_class1", nullable = false)
    private Boolean achievedClass1 = false;

    @Column(name = "achieved_class2", nullable = false)
    private Boolean achievedClass2 = false;

    @Column(name = "achieved_class3", nullable = false)
    private Boolean achievedClass3 = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_attendance_mileage_id")
    private MileageLedger receivedAttendanceMileage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_class1_mileage_id")
    private MileageLedger receivedClass1Mileage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_class2_mileage_id")
    private MileageLedger receivedClass2Mileage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_class3_mileage_id")
    private MileageLedger receivedClass3Mileage;
}

