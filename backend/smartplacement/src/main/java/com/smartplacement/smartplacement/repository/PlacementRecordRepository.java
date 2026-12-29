package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.PlacementRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlacementRecordRepository extends JpaRepository<PlacementRecord, Long> {

    Optional<PlacementRecord> findByStudentId(Long studentId);

    // --- Analytics Aggregation Queries (FR-136 & FR-137) ---
    @Query("SELECT MAX(p.packageCtc) FROM PlacementRecord p")
    Double findHighestPackage();

    @Query("SELECT AVG(p.packageCtc) FROM PlacementRecord p")
    Double findAveragePackage();

    @Query("SELECT p.packageCtc FROM PlacementRecord p ORDER BY p.packageCtc ASC")
    List<Double> findAllPackagesSorted();

    @Query("SELECT p.student.department, COUNT(p) FROM PlacementRecord p GROUP BY p.student.department")
    List<Object[]> countPlacedByDepartment();

    @Query("SELECT p.company.name, COUNT(p) FROM PlacementRecord p GROUP BY p.company.name ORDER BY COUNT(p) DESC")
    List<Object[]> countPlacedByCompany();
}