package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.entity.Interview.InterviewStatus;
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
public class InterviewService {

    private final RecruitmentRoundRepository roundRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewFeedbackRepository feedbackRepository;
    private final JobApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    // 1. Create a Recruitment Round for a Job
    @Transactional
    public RecruitmentRoundResponse addRoundToJob(Long jobId, RecruitmentRoundRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        RecruitmentRound round = RecruitmentRound.builder()
                .job(job)
                .roundNumber(request.getRoundNumber())
                .roundName(request.getRoundName())
                .roundType(request.getRoundType())
                .description(request.getDescription())
                .build();

        RecruitmentRound saved = roundRepository.save(round);
        return mapToRoundResponse(saved);
    }

    // 2. Get All Rounds for a Job
    @Transactional(readOnly = true)
    public List<RecruitmentRoundResponse> getRoundsByJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job", "id", jobId);
        }
        return roundRepository.findByJobIdOrderByRoundNumberAsc(jobId)
                .stream()
                .map(this::mapToRoundResponse)
                .collect(Collectors.toList());
    }

    // 3. Schedule Interview
    @Transactional
    public InterviewResponse scheduleInterview(InterviewScheduleRequest request) {
        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("JobApplication", "id", request.getApplicationId()));

        RecruitmentRound round = roundRepository.findById(request.getRoundId())
                .orElseThrow(() -> new ResourceNotFoundException("RecruitmentRound", "id", request.getRoundId()));

        if (!round.getJob().getId().equals(application.getJob().getId())) {
            throw new BadRequestException("This round does not belong to the applied job!");
        }

        Interview interview = Interview.builder()
                .application(application)
                .round(round)
                .interviewerName(request.getInterviewerName())
                .interviewerEmail(request.getInterviewerEmail())
                .scheduledAt(request.getScheduledAt())
                .interviewType(request.getInterviewType())
                .meetingLink(request.getMeetingLink())
                .venue(request.getVenue())
                .status(InterviewStatus.SCHEDULED)
                .build();

        Interview savedInterview = interviewRepository.save(interview);

        // Auto-update candidate status to INTERVIEW_SCHEDULED
        if (application.getStatus() != ApplicationStatus.INTERVIEW_SCHEDULED) {
            ApplicationStatus oldStatus = application.getStatus();
            application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            applicationRepository.save(application);

            historyRepository.save(ApplicationStatusHistory.builder()
                    .application(application)
                    .previousStatus(oldStatus)
                    .newStatus(ApplicationStatus.INTERVIEW_SCHEDULED)
                    .comment("Interview scheduled for round: " + round.getRoundName())
                    .build());
        }

        notificationService.notifyUser(
                application.getStudent().getUser(),
                "Interview Scheduled: " + application.getJob().getTitle(),
                "Round '" + round.getRoundName() + "' at " + application.getJob().getCompany().getName()
                        + " is scheduled for " + request.getScheduledAt() + ".",
                "INTERVIEW"
        );

        return mapToInterviewResponse(savedInterview);
    }

    // 4. Get Student's Upcoming Interviews (Student Dashboard)
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return interviewRepository.findByApplicationStudentIdOrderByScheduledAtAsc(studentId)
                .stream()
                .map(this::mapToInterviewResponse)
                .collect(Collectors.toList());
    }

    // 5. Submit Interview Feedback (Interviewer / Recruiter)
    @Transactional
    public InterviewResponse submitFeedback(Long interviewId, InterviewFeedbackRequest request) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", interviewId));

        if (feedbackRepository.findByInterviewId(interviewId).isPresent()) {
            throw new BadRequestException("Feedback has already been submitted for this interview!");
        }

        InterviewFeedback feedback = InterviewFeedback.builder()
                .interview(interview)
                .technicalScore(request.getTechnicalScore())
                .communicationScore(request.getCommunicationScore())
                .overallRating(request.getOverallRating())
                .recommendation(request.getRecommendation())
                .feedbackComments(request.getFeedbackComments())
                .build();

        feedbackRepository.save(feedback);

        // Mark interview as COMPLETED
        interview.setStatus(InterviewStatus.COMPLETED);
        Interview updatedInterview = interviewRepository.save(interview);

        return mapToInterviewResponse(updatedInterview);
    }

    // 6. Get All Interviews for a Job (Recruiter / TPO)
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job", "id", jobId);
        }
        return interviewRepository.findByApplicationJobIdOrderByScheduledAtAsc(jobId)
                .stream()
                .map(this::mapToInterviewResponse)
                .collect(Collectors.toList());
    }

    // 7. Reschedule Interview (FR-78)
    @Transactional
    public InterviewResponse rescheduleInterview(Long interviewId, InterviewRescheduleRequest request) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", interviewId));

        interview.setScheduledAt(request.getScheduledAt());
        if (request.getInterviewType() != null) {
            interview.setInterviewType(request.getInterviewType());
        }
        if (request.getMeetingLink() != null) {
            interview.setMeetingLink(request.getMeetingLink());
        }
        if (request.getVenue() != null) {
            interview.setVenue(request.getVenue());
        }
        interview.setStatus(InterviewStatus.RESCHEDULED);

        Interview saved = interviewRepository.save(interview);

        JobApplication app = interview.getApplication();
        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Interview Rescheduled: " + app.getJob().getTitle(),
                "Your '" + interview.getRound().getRoundName() + "' interview at "
                        + app.getJob().getCompany().getName() + " has been rescheduled to " + request.getScheduledAt() + ".",
                "INTERVIEW"
        );

        return mapToInterviewResponse(saved);
    }

    // --- Helpers / Mappers ---
    private RecruitmentRoundResponse mapToRoundResponse(RecruitmentRound r) {
        return RecruitmentRoundResponse.builder()
                .id(r.getId())
                .jobId(r.getJob().getId())
                .roundNumber(r.getRoundNumber())
                .roundName(r.getRoundName())
                .roundType(r.getRoundType())
                .description(r.getDescription())
                .build();
    }

    private InterviewResponse mapToInterviewResponse(Interview i) {
        Student s = i.getApplication().getStudent();
        Job j = i.getApplication().getJob();
        String studentName = s.getUser() != null ? s.getUser().getFirstName() + " " + s.getUser().getLastName() : "Unknown";
        String studentEmail = s.getUser() != null ? s.getUser().getEmail() : null;

        InterviewFeedbackResponse fbResponse = feedbackRepository.findByInterviewId(i.getId())
                .map(fb -> InterviewFeedbackResponse.builder()
                        .id(fb.getId())
                        .interviewId(i.getId())
                        .technicalScore(fb.getTechnicalScore())
                        .communicationScore(fb.getCommunicationScore())
                        .overallRating(fb.getOverallRating())
                        .recommendation(fb.getRecommendation())
                        .feedbackComments(fb.getFeedbackComments())
                        .submittedAt(fb.getSubmittedAt())
                        .build())
                .orElse(null);

        return InterviewResponse.builder()
                .id(i.getId())
                .applicationId(i.getApplication().getId())
                .studentName(studentName)
                .studentEmail(studentEmail)
                .rollNumber(s.getRollNumber())
                .jobId(j.getId())
                .jobTitle(j.getTitle())
                .companyName(j.getCompany().getName())
                .roundId(i.getRound().getId())
                .roundName(i.getRound().getRoundName())
                .interviewerName(i.getInterviewerName())
                .interviewerEmail(i.getInterviewerEmail())
                .scheduledAt(i.getScheduledAt())
                .interviewType(i.getInterviewType())
                .meetingLink(i.getMeetingLink())
                .venue(i.getVenue())
                .status(i.getStatus())
                .feedback(fbResponse)
                .createdAt(i.getCreatedAt())
                .build();
    }
}