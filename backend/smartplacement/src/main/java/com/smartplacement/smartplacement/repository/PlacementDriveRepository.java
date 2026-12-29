package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.PlacementDrive;
import com.smartplacement.smartplacement.entity.PlacementDrive.DriveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {

    // Active drives open for student registrations
    List<PlacementDrive> findByStatusAndRegistrationDeadlineAfterOrderByDriveDateAsc(
            DriveStatus status, LocalDateTime now);

    List<PlacementDrive> findByCompanyIdOrderByDriveDateDesc(Long companyId);

    List<PlacementDrive> findByStatus(DriveStatus status);
}