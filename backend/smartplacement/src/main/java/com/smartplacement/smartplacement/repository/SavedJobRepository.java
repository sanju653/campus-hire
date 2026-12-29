package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {

    List<SavedJob> findByStudentIdOrderBySavedAtDesc(Long studentId);

    Optional<SavedJob> findByStudentIdAndJobId(Long studentId, Long jobId);
}
