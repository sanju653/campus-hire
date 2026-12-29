package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.OfferRequest;
import com.smartplacement.smartplacement.dto.OfferResponse;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.entity.Offer.OfferStatus;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository offerRepository;
    private final PlacementRecordRepository placementRecordRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    // 1. Recruiter creates an Offer
    @Transactional
    public OfferResponse createOffer(OfferRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", request.getCompanyId()));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", request.getStudentId()));

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", request.getJobId()));

        Offer offer = Offer.builder()
                .company(company)
                .student(student)
                .job(job)
                .ctc(request.getCtc())
                .baseSalary(request.getBaseSalary())
                .joiningDate(request.getJoiningDate())
                .acceptanceDeadline(request.getAcceptanceDeadline())
                .offerLetterUrl(request.getOfferLetterUrl())
                .status(OfferStatus.PENDING)
                .build();

        Offer saved = offerRepository.save(offer);

        // Update Job Application status to OFFER_RECEIVED
        applicationRepository.findByStudentIdAndJobId(student.getId(), job.getId())
                .ifPresent(app -> {
                    app.setStatus(JobApplication.ApplicationStatus.OFFER_RECEIVED);
                    applicationRepository.save(app);
                });

        notificationService.notifyUser(
                student.getUser(),
                "New Job Offer: " + job.getTitle(),
                company.getName() + " has extended an offer of ₹" + request.getCtc() + " LPA for " + job.getTitle() + ".",
                "OFFER"
        );

        return mapToResponse(saved);
    }

    // 2. Student accepts an Offer (FR-84 & FR-87)
    @Transactional
    public OfferResponse acceptOffer(Long offerId) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", offerId));

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new BadRequestException("Offer cannot be accepted. Current status: " + offer.getStatus());
        }

        if (offer.getAcceptanceDeadline().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Offer acceptance deadline has expired!");
        }

        offer.setStatus(OfferStatus.ACCEPTED);
        offerRepository.save(offer);

        Student student = offer.getStudent();
        student.setIsPlaced(true);
        studentRepository.save(student);

        // Create official permanent PlacementRecord
        String currentAcademicYear = Year.now().getValue() + "-" + (Year.now().getValue() + 1);
        PlacementRecord record = PlacementRecord.builder()
                .student(student)
                .company(offer.getCompany())
                .job(offer.getJob())
                .offer(offer)
                .packageCtc(offer.getCtc())
                .joiningDate(offer.getJoiningDate())
                .academicYear(currentAcademicYear)
                .build();
        placementRecordRepository.save(record);

        // Update Job Application status to OFFER_ACCEPTED
        applicationRepository.findByStudentIdAndJobId(student.getId(), offer.getJob().getId())
                .ifPresent(app -> {
                    app.setStatus(JobApplication.ApplicationStatus.OFFER_ACCEPTED);
                    applicationRepository.save(app);
                });

        return mapToResponse(offer);
    }

    // 3. Student declines an Offer
    @Transactional
    public OfferResponse declineOffer(Long offerId) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", offerId));

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new BadRequestException("Cannot decline offer with status: " + offer.getStatus());
        }

        offer.setStatus(OfferStatus.DECLINED);
        Offer saved = offerRepository.save(offer);

        applicationRepository.findByStudentIdAndJobId(offer.getStudent().getId(), offer.getJob().getId())
                .ifPresent(app -> {
                    app.setStatus(JobApplication.ApplicationStatus.OFFER_DECLINED);
                    applicationRepository.save(app);
                });

        return mapToResponse(saved);
    }

    // 4. View offers of a Student
    @Transactional(readOnly = true)
    public List<OfferResponse> getOffersByStudent(Long studentId) {
        return offerRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private OfferResponse mapToResponse(Offer o) {
        Student s = o.getStudent();
        String studentName = s.getUser() != null ? s.getUser().getFirstName() + " " + s.getUser().getLastName() : "Unknown";

        return OfferResponse.builder()
                .id(o.getId())
                .companyId(o.getCompany().getId())
                .companyName(o.getCompany().getName())
                .studentId(s.getId())
                .studentName(studentName)
                .rollNumber(s.getRollNumber())
                .department(s.getDepartment())
                .jobId(o.getJob().getId())
                .jobTitle(o.getJob().getTitle())
                .ctc(o.getCtc())
                .baseSalary(o.getBaseSalary())
                .joiningDate(o.getJoiningDate())
                .acceptanceDeadline(o.getAcceptanceDeadline())
                .offerLetterUrl(o.getOfferLetterUrl())
                .status(o.getStatus())
                .createdAt(o.getCreatedAt())
                .build();
    }
}