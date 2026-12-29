package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.CompanyRequest;
import com.smartplacement.smartplacement.dto.CompanyResponse;
import com.smartplacement.smartplacement.entity.Company.VerificationStatus;
import com.smartplacement.smartplacement.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CompanyController {

    private final CompanyService companyService;

    // 1. Register a new company
    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> createCompany(
            @Valid @RequestBody CompanyRequest request) {
        CompanyResponse response = companyService.createCompany(request);
        return new ResponseEntity<>(
                ApiResponse.success("Company registered successfully (Pending verification)", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get company by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(@PathVariable Long id) {
        CompanyResponse response = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.success("Company retrieved successfully", response));
    }

    // 3. Get all verified companies (For Students)
    @GetMapping("/verified")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getVerifiedCompanies() {
        List<CompanyResponse> companies = companyService.getVerifiedCompanies();
        return ResponseEntity.ok(ApiResponse.success("Verified companies retrieved", companies));
    }

    // 4. Get all companies (For TPO / Admin)
    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies() {
        List<CompanyResponse> companies = companyService.getAllCompanies();
        return ResponseEntity.ok(ApiResponse.success("All companies retrieved", companies));
    }

    // 5. TPO verifies or rejects a company (FR-27)
    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateVerificationStatus(
            @PathVariable Long id,
            @RequestParam VerificationStatus status) {
        CompanyResponse response = companyService.updateVerificationStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Company verification status updated to " + status, response));
    }
}