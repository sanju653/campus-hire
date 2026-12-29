package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.EligibilityCheckResponse;
import com.smartplacement.smartplacement.dto.EligibilityCheckResponse.CriterionResult;
import com.smartplacement.smartplacement.dto.JobRecommendationResponse;
import com.smartplacement.smartplacement.entity.Job;
import com.smartplacement.smartplacement.entity.Job.JobStatus;
import com.smartplacement.smartplacement.entity.JobSkill;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentSkill;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final EligibilityService eligibilityService;

    /**
     * Evaluates all active published jobs for a student using:
     * - 70% weight: Skill overlap (matched vs missing required skills)
     * - 30% weight: 7-point academic eligibility pass ratio
     * Sorted descending by matchScore.
     */
    @Transactional(readOnly = true)
    public List<JobRecommendationResponse> getRecommendationsForStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        Set<String> studentSkillsLower = student.getSkills().stream()
                .map(StudentSkill::getSkillName)
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.trim().toLowerCase())
                .collect(Collectors.toSet());

        List<Job> activeJobs = jobRepository.findByStatusAndDeadlineAfterOrderByCreatedAtDesc(
                JobStatus.PUBLISHED, LocalDateTime.now());

        List<JobRecommendationResponse> recommendations = new ArrayList<>();

        for (Job job : activeJobs) {
            List<String> matchedSkills = new ArrayList<>();
            List<String> missingSkills = new ArrayList<>();

            List<JobSkill> requiredSkills = job.getRequiredSkills();
            if (requiredSkills != null) {
                for (JobSkill js : requiredSkills) {
                    String skillName = js.getSkillName();
                    if (skillName == null || skillName.isBlank()) continue;
                    if (studentSkillsLower.contains(skillName.trim().toLowerCase())) {
                        matchedSkills.add(skillName);
                    } else {
                        missingSkills.add(skillName);
                    }
                }
            }

            int totalSkills = matchedSkills.size() + missingSkills.size();
            double skillRatio = totalSkills > 0
                    ? (double) matchedSkills.size() / totalSkills
                    : 1.0;

            EligibilityCheckResponse eligibility = eligibilityService.checkEligibility(studentId, job.getId());
            List<CriterionResult> criteria = eligibility.getCriteria();
            double eligibilityRatio;
            if (eligibility.isEligible() || criteria == null || criteria.isEmpty()) {
                eligibilityRatio = eligibility.isEligible() ? 1.0 : 0.0;
            } else {
                long passedCount = criteria.stream().filter(CriterionResult::isPassed).count();
                eligibilityRatio = (double) passedCount / criteria.size();
            }

            int matchScore = (int) Math.round((skillRatio * 70.0) + (eligibilityRatio * 30.0));
            matchScore = Math.min(100, Math.max(0, matchScore));

            recommendations.add(JobRecommendationResponse.builder()
                    .jobId(job.getId())
                    .jobTitle(job.getTitle())
                    .companyName(job.getCompany().getName())
                    .location(job.getLocation())
                    .workMode(job.getWorkMode() != null ? job.getWorkMode().name() : "ON_SITE")
                    .ctc(job.getCtc())
                    .deadline(job.getDeadline())
                    .matchScore(matchScore)
                    .eligible(eligibility.isEligible())
                    .matchedSkills(matchedSkills)
                    .missingSkills(missingSkills)
                    .build());
        }

        recommendations.sort(Comparator.comparingInt(JobRecommendationResponse::getMatchScore).reversed());
        return recommendations;
    }
}
