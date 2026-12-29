package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    boolean existsByGraduationYear(Integer graduationYear);
    List<Batch> findAllByOrderByGraduationYearAsc();
}
