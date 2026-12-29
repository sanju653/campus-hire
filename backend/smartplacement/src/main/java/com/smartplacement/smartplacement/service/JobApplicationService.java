package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.entity.JobApplication.ApplicationStatus;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final StudentResumeRepository resumeRepository;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;

    @Transactional
    public JobApplicationResponse applyForJob(JobApplicationRequest request) {
        Long studentId = request.getStudentId();
        Long jobId = request.getJobId();

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        // 1. Check if Job is PUBLISHED
        if (job.getStatus() != Job.JobStatus.PUBLISHED) {
            throw new BadRequestException("Cannot apply: Job is not accepting applications (Status: " + job.getStatus() + ")");
        }

        // 2. Check Application Deadline
        if (job.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Application deadline for this job has expired!");
        }

        // 3. Check for Duplicate Application (FR-46)
        if (applicationRepository.existsByStudentIdAndJobId(studentId, jobId)) {
            throw new BadRequestException("You have already applied for this job!");
        }

        // 4. Server-Side Smart Eligibility Check (Cannot be bypassed)
        EligibilityCheckResponse eligibility = eligibilityService.checkEligibility(studentId, jobId);
        if (!eligibility.isEligible()) {
            throw new BadRequestException("You do not meet the minimum eligibility requirements for this job!");
        }

        // 5. Select Resume: Use requested resume OR student's default resume
        StudentResume resume;
        if (request.getResumeId() != null) {
            resume = resumeRepository.findById(request.getResumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", request.getResumeId()));
        } else {
            resume = resumeRepository.findByStudentIdAndIsDefaultTrue(studentId)
                    .orElseThrow(() -> new BadRequestException("No default resume found. Please upload or select a resume before applying!"));
        }

        // 6. Save Application
        JobApplication application = JobApplication.builder()
                .student(student)
                .job(job)
                .resume(resume)
                .status(ApplicationStatus.APPLIED)
                .build();

        JobApplication saved = applicationRepository.save(application);

        // 7. Record Initial Status in History (FR-51)
        ApplicationStatusHistory history = ApplicationStatusHistory.builder()
                .application(saved)
                .previousStatus(null)
                .newStatus(ApplicationStatus.APPLIED)
                .comment("Application submitted by student")
                .build();
        historyRepository.save(history);

        notificationService.notifyUser(
                student.getUser(),
                "Application Submitted: " + job.getTitle(),
                "Your application for " + job.getTitle() + " at " + job.getCompany().getName() + " has been submitted.",
                "APPLICATION"
        );

        return mapToResponse(saved);
    }

    // List all applications of a student (For Student Dashboard)
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplicationsByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // List all applicants for a job (For Recruiter Dashboard)
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplicantsByJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job", "id", jobId);
        }
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Update candidate status (For Recruiter / TPO)
    @Transactional
    public JobApplicationResponse updateStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
        JobApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("JobApplication", "id", applicationId));

        ApplicationStatus oldStatus = app.getStatus();
        ApplicationStatus newStatus = request.getStatus();

        if (oldStatus == newStatus) {
            return mapToResponse(app);
        }

        // Record history
        ApplicationStatusHistory history = ApplicationStatusHistory.builder()
                .application(app)
                .previousStatus(oldStatus)
                .newStatus(newStatus)
                .comment(request.getComment() != null ? request.getComment() : "Status updated to " + newStatus)
                .build();
        historyRepository.save(history);

        app.setStatus(newStatus);
        if (request.getRecruiterNotes() != null) {
            app.setRecruiterNotes(request.getRecruiterNotes());
        }

        JobApplication updated = applicationRepository.save(app);

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Application Status: " + newStatus,
                "Your application for " + app.getJob().getTitle() + " at " + app.getJob().getCompany().getName() + " is now " + newStatus + ".",
                "APPLICATION"
        );

        return mapToResponse(updated);
    }

    // Get status change history
    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> getApplicationHistory(Long applicationId) {
        return historyRepository.findByApplicationIdOrderByChangedAtAsc(applicationId).stream()
                .map(h -> StatusHistoryResponse.builder()
                        .id(h.getId())
                        .previousStatus(h.getPreviousStatus())
                        .newStatus(h.getNewStatus())
                        .comment(h.getComment())
                        .changedAt(h.getChangedAt())
                        .build())
                .collect(Collectors.toList());
    }

    // Student withdraws their own application (FR-48)
    @Transactional
    public JobApplicationResponse withdrawApplication(Long applicationId, Long studentId) {
        JobApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("JobApplication", "id", applicationId));

        if (!app.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("You can only withdraw your own application.");
        }

        ApplicationStatus oldStatus = app.getStatus();
        if (oldStatus == ApplicationStatus.OFFER_ACCEPTED
                || oldStatus == ApplicationStatus.REJECTED
                || oldStatus == ApplicationStatus.WITHDRAWN) {
            throw new BadRequestException("Cannot withdraw application with status: " + oldStatus);
        }

        app.setStatus(ApplicationStatus.WITHDRAWN);
        JobApplication updated = applicationRepository.save(app);

        historyRepository.save(ApplicationStatusHistory.builder()
                .application(updated)
                .previousStatus(oldStatus)
                .newStatus(ApplicationStatus.WITHDRAWN)
                .comment("Application withdrawn by student")
                .build());

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Application Withdrawn: " + app.getJob().getTitle(),
                "You withdrew your application for " + app.getJob().getTitle() + " at " + app.getJob().getCompany().getName() + ".",
                "APPLICATION"
        );

        return mapToResponse(updated);
    }

    // Bulk status update for Recruiter (FR-68)
    @Transactional
    public List<JobApplicationResponse> bulkUpdateStatus(BulkStatusUpdateRequest request) {
        List<JobApplication> apps = applicationRepository.findAllById(request.getApplicationIds());
        for (JobApplication app : apps) {
            ApplicationStatus oldStatus = app.getStatus();
            ApplicationStatus newStatus = request.getStatus();
            if (oldStatus == newStatus) continue;

            historyRepository.save(ApplicationStatusHistory.builder()
                    .application(app)
                    .previousStatus(oldStatus)
                    .newStatus(newStatus)
                    .comment(request.getComment() != null ? request.getComment() : "Bulk status updated to " + newStatus)
                    .build());

            app.setStatus(newStatus);
            applicationRepository.save(app);

            notificationService.notifyUser(
                    app.getStudent().getUser(),
                    "Application Status: " + newStatus,
                    "Your application for " + app.getJob().getTitle() + " at " + app.getJob().getCompany().getName() + " is now " + newStatus + ".",
                    "APPLICATION"
            );
        }
        return apps.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private JobApplicationResponse mapToResponse(JobApplication a) {
        Student s = a.getStudent();
        Job j = a.getJob();
        String studentName = s.getUser() != null ? s.getUser().getFirstName() + " " + s.getUser().getLastName() : "Unknown";

        return JobApplicationResponse.builder()
                .id(a.getId())
                .studentId(s.getId())
                .studentName(studentName)
                .rollNumber(s.getRollNumber())
                .department(s.getDepartment())
                .cgpa(s.getCgpa())
                .activeBacklogs(s.getActiveBacklogs())
                .jobId(j.getId())
                .jobTitle(j.getTitle())
                .companyId(j.getCompany().getId())
                .companyName(j.getCompany().getName())
                .ctc(j.getCtc())
                .resumeId(a.getResume() != null ? a.getResume().getId() : null)
                .resumeTitle(a.getResume() != null ? a.getResume().getResumeTitle() : null)
                .resumeUrl(a.getResume() != null ? a.getResume().getFileUrl() : null)
                .status(a.getStatus())
                .recruiterNotes(a.getRecruiterNotes())
                .appliedAt(a.getAppliedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}