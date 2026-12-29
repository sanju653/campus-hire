package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.PlacementAnalyticsResponse;
import com.smartplacement.smartplacement.dto.PlacementAnalyticsResponse.CompanyStat;
import com.smartplacement.smartplacement.dto.PlacementAnalyticsResponse.DepartmentStat;
import com.smartplacement.smartplacement.entity.Job.JobStatus;
import com.smartplacement.smartplacement.entity.PlacementRecord;
import com.smartplacement.smartplacement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final StudentRepository studentRepository;
    private final PlacementRecordRepository placementRecordRepository;
    private final OfferRepository offerRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public PlacementAnalyticsResponse getPlacementOverview() {
        long totalStudents = studentRepository.count();
        long placedStudents = placementRecordRepository.count();
        long unplacedStudents = Math.max(0, totalStudents - placedStudents);

        double placementPct = totalStudents > 0
                ? Math.round(((double) placedStudents / totalStudents) * 10000.0) / 100.0
                : 0.0;

        Double highestPackage = placementRecordRepository.findHighestPackage();
        Double avgPackage = placementRecordRepository.findAveragePackage();
        if (avgPackage != null) {
            avgPackage = Math.round(avgPackage * 100.0) / 100.0;
        }

        // Compute Median Package (FR-137)
        List<Double> sortedPackages = placementRecordRepository.findAllPackagesSorted();
        double medianPackage = 0.0;
        if (!sortedPackages.isEmpty()) {
            int n = sortedPackages.size();
            medianPackage = (n % 2 == 1)
                    ? sortedPackages.get(n / 2)
                    : (sortedPackages.get(n / 2 - 1) + sortedPackages.get(n / 2)) / 2.0;
            medianPackage = Math.round(medianPackage * 100.0) / 100.0;
        }

        // Branch-wise stats
        List<DepartmentStat> departmentStats = placementRecordRepository.countPlacedByDepartment().stream()
                .map(row -> new DepartmentStat((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());

        // Top hiring companies
        List<CompanyStat> companyStats = placementRecordRepository.countPlacedByCompany().stream()
                .map(row -> new CompanyStat((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());

        return PlacementAnalyticsResponse.builder()
                .totalStudents(totalStudents)
                .placedStudents(placedStudents)
                .unplacedStudents(unplacedStudents)
                .placementPercentage(placementPct)
                .totalCompanies(companyRepository.count())
                .totalOffers(offerRepository.count())
                .activeJobs(jobRepository.findByStatusAndDeadlineAfterOrderByCreatedAtDesc(JobStatus.PUBLISHED, LocalDateTime.now()).size())
                .highestPackage(highestPackage != null ? highestPackage : 0.0)
                .averagePackage(avgPackage != null ? avgPackage : 0.0)
                .medianPackage(medianPackage)
                .departmentStats(departmentStats)
                .topCompanies(companyStats)
                .build();
    }

    // Export Placement Records as CSV (FR-141 & FR-142)
    @Transactional(readOnly = true)
    public String exportPlacementCsv() {
        List<PlacementRecord> records = placementRecordRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("Record ID,Student Name,Roll Number,Department,Batch Year,Company,Job Title,Package (LPA),Joining Date,Academic Year\n");

        for (PlacementRecord r : records) {
            String studentName = r.getStudent().getUser() != null
                    ? r.getStudent().getUser().getFirstName() + " " + r.getStudent().getUser().getLastName()
                    : "Student";
            sb.append(r.getId()).append(',')
              .append(escapeCsv(studentName)).append(',')
              .append(escapeCsv(r.getStudent().getRollNumber())).append(',')
              .append(escapeCsv(r.getStudent().getDepartment())).append(',')
              .append(r.getStudent().getGraduationYear() != null ? r.getStudent().getGraduationYear() : "").append(',')
              .append(escapeCsv(r.getCompany().getName())).append(',')
              .append(escapeCsv(r.getJob().getTitle())).append(',')
              .append(r.getPackageCtc() != null ? r.getPackageCtc() : 0.0).append(',')
              .append(r.getJoiningDate() != null ? r.getJoiningDate() : "").append(',')
              .append(escapeCsv(r.getAcademicYear())).append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        String escaped = val.replace("\"", "\"\"");
        return (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n"))
                ? "\"" + escaped + "\""
                : escaped;
    }
}