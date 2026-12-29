package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.JobRequest;
import com.smartplacement.smartplacement.dto.JobResponse;
import com.smartplacement.smartplacement.dto.JobSkillDto;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.entity.Job.JobStatus;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.CompanyRepository;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.RecruiterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final RecruiterRepository recruiterRepository;

    @Transactional
    public JobResponse createJob(JobRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", request.getCompanyId()));

        if (company.getVerificationStatus() != Company.VerificationStatus.VERIFIED) {
            throw new BadRequestException("Cannot post jobs: Company is not verified by TPO yet!");
        }

        Recruiter recruiter = null;
        if (request.getRecruiterId() != null) {
            recruiter = recruiterRepository.findById(request.getRecruiterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Recruiter", "id", request.getRecruiterId()));
        }

        Job job = Job.builder()
                .company(company)
                .recruiter(recruiter)
                .title(request.getTitle())
                .description(request.getDescription())
                .responsibilities(request.getResponsibilities())
                .jobType(request.getJobType())
                .workMode(request.getWorkMode() != null ? request.getWorkMode() : Job.WorkMode.ON_SITE)
                .location(request.getLocation())
                .ctc(request.getCtc())
                .stipend(request.getStipend())
                .vacancies(request.getVacancies())
                .deadline(request.getDeadline())
                .status(JobStatus.PUBLISHED) // Or DRAFT if they want to review first
                .minCgpa(request.getMinCgpa() != null ? request.getMinCgpa() : 0.0)
                .minTenthPercentage(request.getMinTenthPercentage() != null ? request.getMinTenthPercentage() : 0.0)
                .minTwelfthPercentage(request.getMinTwelfthPercentage() != null ? request.getMinTwelfthPercentage() : 0.0)
                .maxActiveBacklogs(request.getMaxActiveBacklogs() != null ? request.getMaxActiveBacklogs() : 0)
                .maxTotalBacklogs(request.getMaxTotalBacklogs() != null ? request.getMaxTotalBacklogs() : 0)
                .eligibleDepartments(request.getEligibleDepartments())
                .eligibleBatchYear(request.getEligibleBatchYear())
                .requiredSkills(new ArrayList<>())
                .build();

        // Attach skills
        if (request.getSkills() != null && !request.getSkills().isEmpty()) {
            for (JobSkillDto dto : request.getSkills()) {
                JobSkill skill = JobSkill.builder()
                        .job(job)
                        .skillName(dto.getSkillName().trim())
                        .isRequired(dto.getIsRequired() != null ? dto.getIsRequired() : true)
                        .build();
                job.getRequiredSkills().add(skill);
            }
        }

        return mapToResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
        return mapToResponse(job);
    }

    // Active Jobs Feed for Students (Published + Not Expired)
    @Transactional(readOnly = true)
    public List<JobResponse> getPublishedActiveJobs() {
        return jobRepository.findByStatusAndDeadlineAfterOrderByCreatedAtDesc(JobStatus.PUBLISHED, LocalDateTime.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Jobs of a specific company (For Recruiter Dashboard)
    @Transactional(readOnly = true)
    public List<JobResponse> getJobsByCompany(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
        return jobRepository.findByCompanyIdOrderByCreatedAtDesc(companyId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // All jobs (For TPO / Admin view)
    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Change job status (PUBLISHED, CLOSED, DRAFT)
    @Transactional
    public JobResponse updateJobStatus(Long id, JobStatus status) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));

        job.setStatus(status);
        return mapToResponse(jobRepository.save(job));
    }

    // Update existing job details (FR-32)
    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setResponsibilities(request.getResponsibilities());
        job.setJobType(request.getJobType());
        if (request.getWorkMode() != null) {
            job.setWorkMode(request.getWorkMode());
        }
        job.setLocation(request.getLocation());
        job.setCtc(request.getCtc());
        job.setStipend(request.getStipend());
        job.setVacancies(request.getVacancies());
        job.setDeadline(request.getDeadline());
        if (request.getMinCgpa() != null) job.setMinCgpa(request.getMinCgpa());
        if (request.getMinTenthPercentage() != null) job.setMinTenthPercentage(request.getMinTenthPercentage());
        if (request.getMinTwelfthPercentage() != null) job.setMinTwelfthPercentage(request.getMinTwelfthPercentage());
        if (request.getMaxActiveBacklogs() != null) job.setMaxActiveBacklogs(request.getMaxActiveBacklogs());
        if (request.getMaxTotalBacklogs() != null) job.setMaxTotalBacklogs(request.getMaxTotalBacklogs());
        job.setEligibleDepartments(request.getEligibleDepartments());
        job.setEligibleBatchYear(request.getEligibleBatchYear());

        if (request.getSkills() != null) {
            job.getRequiredSkills().clear();
            for (JobSkillDto dto : request.getSkills()) {
                if (dto.getSkillName() == null || dto.getSkillName().isBlank()) continue;
                job.getRequiredSkills().add(JobSkill.builder()
                        .job(job)
                        .skillName(dto.getSkillName().trim())
                        .isRequired(dto.getIsRequired() != null ? dto.getIsRequired() : true)
                        .build());
            }
        }

        return mapToResponse(jobRepository.save(job));
    }

    private JobResponse mapToResponse(Job j) {
        List<JobSkillDto> skills = j.getRequiredSkills().stream()
                .map(s -> JobSkillDto.builder()
                        .skillName(s.getSkillName())
                        .isRequired(s.getIsRequired())
                        .build())
                .collect(Collectors.toList());

        String recruiterName = null;
        if (j.getRecruiter() != null && j.getRecruiter().getUser() != null) {
            recruiterName = j.getRecruiter().getUser().getFirstName() + " " + j.getRecruiter().getUser().getLastName();
        }

        return JobResponse.builder()
                .id(j.getId())
                .companyId(j.getCompany().getId())
                .companyName(j.getCompany().getName())
                .companyLogoUrl(j.getCompany().getLogoUrl())
                .recruiterId(j.getRecruiter() != null ? j.getRecruiter().getId() : null)
                .recruiterName(recruiterName)
                .title(j.getTitle())
                .description(j.getDescription())
                .responsibilities(j.getResponsibilities())
                .jobType(j.getJobType())
                .workMode(j.getWorkMode())
                .location(j.getLocation())
                .ctc(j.getCtc())
                .stipend(j.getStipend())
                .vacancies(j.getVacancies())
                .deadline(j.getDeadline())
                .status(j.getStatus())
                .minCgpa(j.getMinCgpa())
                .minTenthPercentage(j.getMinTenthPercentage())
                .minTwelfthPercentage(j.getMinTwelfthPercentage())
                .maxActiveBacklogs(j.getMaxActiveBacklogs())
                .maxTotalBacklogs(j.getMaxTotalBacklogs())
                .eligibleDepartments(j.getEligibleDepartments())
                .eligibleBatchYear(j.getEligibleBatchYear())
                .skills(skills)
                .createdAt(j.getCreatedAt())
                .updatedAt(j.getUpdatedAt())
                .build();
    }
}