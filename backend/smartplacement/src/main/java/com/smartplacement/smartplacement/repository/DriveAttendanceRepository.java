package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.DriveAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriveAttendanceRepository extends JpaRepository<DriveAttendance, Long> {

    Optional<DriveAttendance> findByRegistrationId(Long registrationId);

    boolean existsByRegistrationId(Long registrationId);

    List<DriveAttendance> findByRegistrationDriveId(Long driveId);

    long countByRegistrationDriveId(Long driveId);
}