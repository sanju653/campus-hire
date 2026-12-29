package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.EligibilityCheckResponse;
import com.smartplacement.smartplacement.dto.EligibilityCheckResponse.CriterionResult;
import com.smartplacement.smartplacement.dto.JobRecommendationResponse;
import com.smartplacement.smartplacement.entity.Company;
import com.smartplacement.smartplacement.entity.Job;
import com.smartplacement.smartplacement.entity.Job.JobStatus;
import com.smartplacement.smartplacement.entity.Job.WorkMode;
import com.smartplacement.smartplacement.entity.JobSkill;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentSkill;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private EligibilityService eligibilityService;

    @InjectMocks
    private RecommendationService recommendationService;

    @Test
    void getRecommendations_scoresAndSortsByMatchDescending() {
        Company company = Company.builder().id(1L).name("Acme Corp").build();

        Student student = Student.builder()
                .id(1L)
                .skills(List.of(
                        StudentSkill.builder().skillName("Java").build(),
                        StudentSkill.builder().skillName("Spring Boot").build()
                ))
                .build();

        Job perfectMatchJob = Job.builder()
                .id(10L)
                .title("Java Backend Developer")
                .company(company)
                .workMode(WorkMode.HYBRID)
                .ctc(12.0)
                .deadline(LocalDateTime.now().plusDays(10))
                .status(JobStatus.PUBLISHED)
                .requiredSkills(List.of(
                        JobSkill.builder().skillName("Java").build(),
                        JobSkill.builder().skillName("Spring Boot").build()
                ))
                .build();

        Job partialMatchJob = Job.builder()
                .id(20L)
                .title("Cloud DevOps Engineer")
                .company(company)
                .workMode(WorkMode.REMOTE)
                .ctc(10.0)
                .deadline(LocalDateTime.now().plusDays(10))
                .status(JobStatus.PUBLISHED)
                .requiredSkills(List.of(
                        JobSkill.builder().skillName("Java").build(),
                        JobSkill.builder().skillName("Docker").build()
                ))
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findByStatusAndDeadlineAfterOrderByCreatedAtDesc(eq(JobStatus.PUBLISHED), any()))
                .thenReturn(List.of(partialMatchJob, perfectMatchJob));

        when(eligibilityService.checkEligibility(1L, 10L)).thenReturn(
                EligibilityCheckResponse.builder().isEligible(true).criteria(List.of()).build()
        );
        when(eligibilityService.checkEligibility(1L, 20L)).thenReturn(
                EligibilityCheckResponse.builder()
                        .isEligible(false)
                        .criteria(List.of(
                                CriterionResult.builder().passed(true).build(),
                                CriterionResult.builder().passed(false).build()
                        ))
                        .build()
        );

        List<JobRecommendationResponse> results = recommendationService.getRecommendationsForStudent(1L);

        assertEquals(2, results.size());
        assertEquals(10L, results.get(0).getJobId());
        assertEquals(100, results.get(0).getMatchScore());
        assertTrue(results.get(0).getMissingSkills().isEmpty());

        // Partial job: 1/2 skills (35 pts) + 1/2 criteria (15 pts) = 50 pts
        assertEquals(20L, results.get(1).getJobId());
        assertEquals(50, results.get(1).getMatchScore());
        assertEquals(List.of("Docker"), results.get(1).getMissingSkills());
    }
}
