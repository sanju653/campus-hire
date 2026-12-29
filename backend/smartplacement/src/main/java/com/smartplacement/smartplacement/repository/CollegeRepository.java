package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.College;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollegeRepository extends JpaRepository<College, Long> {
    boolean existsByNameIgnoreCase(String name);
}
