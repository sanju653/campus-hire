package com.smartplacement.smartplacement.repository;

import com.smartplacement.smartplacement.entity.Offer;
import com.smartplacement.smartplacement.entity.Offer.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {

    // All offers received by a student (Supports multiple offers - FR-86)
    List<Offer> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    // All offers rolled out by a company
    List<Offer> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Offer> findByJobId(Long jobId);

    List<Offer> findByStatus(OfferStatus status);
}