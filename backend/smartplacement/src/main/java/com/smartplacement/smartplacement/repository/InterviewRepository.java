package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    // All interviews for a specific job application
    List<Interview> findByApplicationIdOrderByScheduledAtDesc(Long applicationId);

    // All interviews for a student across all jobs (Student dashboard interview schedule)
    List<Interview> findByApplicationStudentIdOrderByScheduledAtAsc(Long studentId);

    // All interviews scheduled for a job
    List<Interview> findByApplicationJobIdOrderByScheduledAtAsc(Long jobId);
}