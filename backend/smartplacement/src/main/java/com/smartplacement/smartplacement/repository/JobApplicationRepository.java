package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.JobApplication;
import com.smartplacement.smartplacement.entity.JobApplication.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // Check if student already applied for this job
    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);

    Optional<JobApplication> findByStudentIdAndJobId(Long studentId, Long jobId);

    // Get all applications submitted by a specific student (Student Portal)
    List<JobApplication> findByStudentIdOrderByAppliedAtDesc(Long studentId);

    // Get all applicants for a job (Recruiter Portal)
    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    // Filter applicants by status (e.g. all SHORTLISTED)
    List<JobApplication> findByJobIdAndStatus(Long jobId, ApplicationStatus status);

    // Total applicants count
    long countByJobId(Long jobId);
}