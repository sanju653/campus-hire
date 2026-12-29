package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Find by unique roll number
    Optional<Student> findByRollNumber(String rollNumber);

    boolean existsByRollNumber(String rollNumber);

    // If you linked User: find student by the logged-in User ID
    Optional<Student> findByUserId(Long userId);

    // Filters for TPO / Recruiters / Eligibility
    List<Student> findByDepartment(String department);

    List<Student> findByGraduationYear(Integer graduationYear);

    List<Student> findByDepartmentAndGraduationYear(String department, Integer graduationYear);

    List<Student> findByIsPlaced(Boolean isPlaced);

    // Custom query to find students eligible by minimum CGPA and max backlogs
    @Query("SELECT s FROM Student s WHERE s.cgpa >= :minCgpa AND s.activeBacklogs <= :maxBacklogs")
    List<Student> findEligibleStudents(@Param("minCgpa") Double minCgpa,
                                       @Param("maxBacklogs") Integer maxBacklogs);
}
