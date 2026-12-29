package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.DriveRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriveRegistrationRepository extends JpaRepository<DriveRegistration, Long> {

    boolean existsByDriveIdAndStudentId(Long driveId, Long studentId);

    Optional<DriveRegistration> findByDriveIdAndStudentId(Long driveId, Long studentId);

    // Look up student registration by the scanned QR token
    Optional<DriveRegistration> findByTicketToken(String ticketToken);

    List<DriveRegistration> findByStudentIdOrderByRegisteredAtDesc(Long studentId);

    List<DriveRegistration> findByDriveIdOrderByRegisteredAtAsc(Long driveId);

    long countByDriveId(Long driveId);
}