package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "drive_attendance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriveAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id", referencedColumnName = "id", nullable = false, unique = true)
    private DriveRegistration registration;

    @CreationTimestamp
    @Column(name = "checked_in_at", updatable = false)
    private LocalDateTime checkedInAt;

    @Column(name = "scanned_by", length = 100)
    private String scannedBy; // Volunteer / TPO who scanned the pass

    @Column(length = 255)
    private String remarks; // e.g. "Verified college ID card"
}