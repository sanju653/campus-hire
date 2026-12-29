package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.EligibilityCheckResponse;
import com.smartplacement.smartplacement.dto.EligibilityCheckResponse.CriterionResult;
import com.smartplacement.smartplacement.entity.Job;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EligibilityService {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public EligibilityCheckResponse checkEligibility(Long studentId, Long jobId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        List<CriterionResult> criteria = new ArrayList<>();
        boolean overallEligible = true;

        // 1. Check CGPA
        if (job.getMinCgpa() != null && job.getMinCgpa() > 0) {
            double actualCgpa = student.getCgpa() != null ? student.getCgpa() : 0.0;
            boolean passed = actualCgpa >= job.getMinCgpa();
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("Minimum CGPA")
                    .requirement(">= " + job.getMinCgpa())
                    .actualValue(String.valueOf(actualCgpa))
                    .passed(passed)
                    .message(passed ? "Passed: CGPA meets requirement" : "Failed: CGPA is below the minimum " + job.getMinCgpa())
                    .build());
        }

        // 2. Check Active Backlogs
        if (job.getMaxActiveBacklogs() != null) {
            int actualBacklogs = student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0;
            boolean passed = actualBacklogs <= job.getMaxActiveBacklogs();
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("Active Backlogs")
                    .requirement("<= " + job.getMaxActiveBacklogs())
                    .actualValue(String.valueOf(actualBacklogs))
                    .passed(passed)
                    .message(passed ? "Passed: Active backlogs within limit" : "Failed: You have " + actualBacklogs + " active backlogs")
                    .build());
        }

        // 3. Check Total Backlogs (History)
        if (job.getMaxTotalBacklogs() != null) {
            int actualTotal = student.getTotalBacklogs() != null ? student.getTotalBacklogs() : 0;
            boolean passed = actualTotal <= job.getMaxTotalBacklogs();
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("Total Backlog History")
                    .requirement("<= " + job.getMaxTotalBacklogs())
                    .actualValue(String.valueOf(actualTotal))
                    .passed(passed)
                    .message(passed ? "Passed: Total backlogs within limit" : "Failed: Exceeded maximum allowed historical backlogs")
                    .build());
        }

        // 4. Check Graduation Batch Year
        if (job.getEligibleBatchYear() != null) {
            int actualYear = student.getGraduationYear() != null ? student.getGraduationYear() : 0;
            boolean passed = actualYear == job.getEligibleBatchYear();
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("Graduation Batch")
                    .requirement(String.valueOf(job.getEligibleBatchYear()))
                    .actualValue(String.valueOf(actualYear))
                    .passed(passed)
                    .message(passed ? "Passed: Graduation batch matches" : "Failed: Only batch " + job.getEligibleBatchYear() + " is eligible")
                    .build());
        }

        // 5. Check Eligible Departments / Branches
        if (job.getEligibleDepartments() != null && !job.getEligibleDepartments().isBlank()) {
            String actualDept = student.getDepartment() != null ? student.getDepartment().trim() : "";
            List<String> allowed = Arrays.stream(job.getEligibleDepartments().split(","))
                    .map(String::trim)
                    .toList();

            boolean passed = allowed.stream().anyMatch(d -> d.equalsIgnoreCase(actualDept));
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("Eligible Department/Branch")
                    .requirement(job.getEligibleDepartments())
                    .actualValue(actualDept)
                    .passed(passed)
                    .message(passed ? "Passed: Department is eligible" : "Failed: Your department is not in the eligible list")
                    .build());
        }

        // 6. Check 10th Percentage
        if (job.getMinTenthPercentage() != null && job.getMinTenthPercentage() > 0) {
            double actual10th = student.getTenthPercentage() != null ? student.getTenthPercentage() : 0.0;
            boolean passed = actual10th >= job.getMinTenthPercentage();
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("10th Percentage")
                    .requirement(">= " + job.getMinTenthPercentage() + "%")
                    .actualValue(actual10th + "%")
                    .passed(passed)
                    .message(passed ? "Passed: 10th marks meet requirement" : "Failed: 10th percentage is below requirement")
                    .build());
        }

        // 7. Check 12th Percentage
        if (job.getMinTwelfthPercentage() != null && job.getMinTwelfthPercentage() > 0) {
            double actual12th = student.getTwelfthPercentage() != null ? student.getTwelfthPercentage() : 0.0;
            boolean passed = actual12th >= job.getMinTwelfthPercentage();
            if (!passed) overallEligible = false;

            criteria.add(CriterionResult.builder()
                    .criterionName("12th Percentage")
                    .requirement(">= " + job.getMinTwelfthPercentage() + "%")
                    .actualValue(actual12th + "%")
                    .passed(passed)
                    .message(passed ? "Passed: 12th marks meet requirement" : "Failed: 12th percentage is below requirement")
                    .build());
        }

        return EligibilityCheckResponse.builder()
                .studentId(student.getId())
                .jobId(job.getId())
                .jobTitle(job.getTitle())
                .companyName(job.getCompany().getName())
                .isEligible(overallEligible)
                .criteria(criteria)
                .build();
    }
}