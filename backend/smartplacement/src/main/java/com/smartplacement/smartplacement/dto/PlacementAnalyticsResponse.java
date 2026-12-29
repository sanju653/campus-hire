package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementAnalyticsResponse {

    private long totalStudents;
    private long placedStudents;
    private long unplacedStudents;
    private double placementPercentage; // e.g. 75.5%

    private long totalCompanies;
    private long totalOffers;
    private long activeJobs;

    private Double highestPackage; // e.g. 18.5 LPA
    private Double averagePackage; // e.g. 12.3 LPA
    private Double medianPackage;  // e.g. 11.0 LPA

    @Builder.Default
    private List<DepartmentStat> departmentStats = new ArrayList<>();

    @Builder.Default
    private List<CompanyStat> topCompanies = new ArrayList<>();

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DepartmentStat {
        private String department;
        private long placedCount;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CompanyStat {
        private String companyName;
        private long hiresCount;
    }
}