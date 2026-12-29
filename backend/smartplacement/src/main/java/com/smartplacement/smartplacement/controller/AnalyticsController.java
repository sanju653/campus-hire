package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.PlacementAnalyticsResponse;
import com.smartplacement.smartplacement.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // TPO Master Placement Dashboard (FR-135 to FR-140)
    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<PlacementAnalyticsResponse>> getPlacementOverview() {
        PlacementAnalyticsResponse response = analyticsService.getPlacementOverview();
        return ResponseEntity.ok(ApiResponse.success("Placement analytics retrieved successfully", response));
    }

    // Export Placement Report as CSV (FR-141 & FR-142)
    @GetMapping("/export/csv")
    @PreAuthorize("hasAnyRole('TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<byte[]> exportPlacementCsv() {
        String csv = analyticsService.exportPlacementCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"placement_report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}