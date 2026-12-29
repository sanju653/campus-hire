package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.Job;
import com.smartplacement.smartplacement.entity.Job.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Fetch published jobs whose application deadline has not passed (For Students)
    List<Job> findByStatusAndDeadlineAfterOrderByCreatedAtDesc(JobStatus status, LocalDateTime now);

    // Fetch all jobs created by a specific company
    List<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    // Fetch all jobs by status
    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);
}