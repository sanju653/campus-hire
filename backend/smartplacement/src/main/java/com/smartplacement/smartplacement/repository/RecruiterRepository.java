package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {

    // Find recruiter by logged-in User ID
    Optional<Recruiter> findByUserId(Long userId);

    // List all recruiters working for a specific company
    List<Recruiter> findByCompanyId(Long companyId);
}