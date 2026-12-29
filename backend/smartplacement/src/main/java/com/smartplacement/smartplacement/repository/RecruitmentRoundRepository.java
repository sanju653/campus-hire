package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.RecruitmentRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecruitmentRoundRepository extends JpaRepository<RecruitmentRound, Long> {
    List<RecruitmentRound> findByJobIdOrderByRoundNumberAsc(Long jobId);
}