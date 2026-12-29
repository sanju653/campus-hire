package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.EligibilityCheckResponse;
import com.smartplacement.smartplacement.entity.Company;
import com.smartplacement.smartplacement.entity.Job;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EligibilityServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private EligibilityService eligibilityService;

    private Student eligibleStudent;
    private Job strictJob;

    @BeforeEach
    void setUp() {
        Company company = Company.builder().id(1L).name("Google").build();

        eligibleStudent = Student.builder()
                .id(10L)
                .cgpa(8.5)
                .activeBacklogs(0)
                .totalBacklogs(0)
                .graduationYear(2026)
                .department("CSE")
                .tenthPercentage(90.0)
                .twelfthPercentage(88.0)
                .build();

        strictJob = Job.builder()
                .id(100L)
                .title("Software Engineer")
                .company(company)
                .minCgpa(7.5)
                .maxActiveBacklogs(0)
                .maxTotalBacklogs(1)
                .eligibleBatchYear(2026)
                .eligibleDepartments("CSE, IT")
                .minTenthPercentage(75.0)
                .minTwelfthPercentage(75.0)
                .build();
    }

    @Test
    void checkEligibility_passesAllSevenCriteria() {
        when(studentRepository.findById(10L)).thenReturn(Optional.of(eligibleStudent));
        when(jobRepository.findById(100L)).thenReturn(Optional.of(strictJob));

        EligibilityCheckResponse response = eligibilityService.checkEligibility(10L, 100L);

        assertTrue(response.isEligible());
        assertEquals(7, response.getCriteria().size());
        assertTrue(response.getCriteria().stream().allMatch(EligibilityCheckResponse.CriterionResult::isPassed));
    }

    @Test
    void checkEligibility_failsCgpaAndActiveBacklogs() {
        eligibleStudent.setCgpa(6.2);
        eligibleStudent.setActiveBacklogs(2);

        when(studentRepository.findById(10L)).thenReturn(Optional.of(eligibleStudent));
        when(jobRepository.findById(100L)).thenReturn(Optional.of(strictJob));

        EligibilityCheckResponse response = eligibilityService.checkEligibility(10L, 100L);

        assertFalse(response.isEligible());
        long failedCount = response.getCriteria().stream().filter(c -> !c.isPassed()).count();
        assertEquals(2, failedCount);
    }

    @Test
    void checkEligibility_failsDepartmentAndBatchYear() {
        eligibleStudent.setDepartment("MECH");
        eligibleStudent.setGraduationYear(2025);

        when(studentRepository.findById(10L)).thenReturn(Optional.of(eligibleStudent));
        when(jobRepository.findById(100L)).thenReturn(Optional.of(strictJob));

        EligibilityCheckResponse response = eligibilityService.checkEligibility(10L, 100L);

        assertFalse(response.isEligible());
        assertTrue(response.getCriteria().stream()
                .anyMatch(c -> c.getCriterionName().equals("Eligible Department/Branch") && !c.isPassed()));
        assertTrue(response.getCriteria().stream()
                .anyMatch(c -> c.getCriterionName().equals("Graduation Batch") && !c.isPassed()));
    }

    @Test
    void checkEligibility_throwsWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> eligibilityService.checkEligibility(99L, 100L));
    }
}
