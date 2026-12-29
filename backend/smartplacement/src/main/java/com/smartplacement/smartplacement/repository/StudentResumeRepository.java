package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.StudentResume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentResumeRepository extends JpaRepository<StudentResume, Long> {
    List<StudentResume> findByStudentId(Long studentId);

    // Find the default resume selected by the student
    Optional<StudentResume> findByStudentIdAndIsDefaultTrue(Long studentId);
}