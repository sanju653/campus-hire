package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.CompanyRequest;
import com.smartplacement.smartplacement.dto.CompanyResponse;
import com.smartplacement.smartplacement.entity.Company;
import com.smartplacement.smartplacement.entity.Company.VerificationStatus;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        String cleanName = request.getName().trim();

        if (companyRepository.existsByNameIgnoreCase(cleanName)) {
            throw new BadRequestException("Company '" + cleanName + "' already exists!");
        }

        Company company = Company.builder()
                .name(cleanName)
                .industry(request.getIndustry())
                .description(request.getDescription())
                .website(request.getWebsite())
                .logoUrl(request.getLogoUrl())
                .location(request.getLocation())
                .verificationStatus(VerificationStatus.PENDING) // Defaults to PENDING until TPO approves
                .build();

        return mapToResponse(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));
        return mapToResponse(company);
    }

    // Students only see VERIFIED companies
    @Transactional(readOnly = true)
    public List<CompanyResponse> getVerifiedCompanies() {
        return companyRepository.findByVerificationStatus(VerificationStatus.VERIFIED)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // TPO / Admin view to see ALL companies (including PENDING)
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // TPO / Admin can VERIFY or REJECT a company (FR-27)
    @Transactional
    public CompanyResponse updateVerificationStatus(Long id, VerificationStatus status) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        company.setVerificationStatus(status);
        return mapToResponse(companyRepository.save(company));
    }

    private CompanyResponse mapToResponse(Company c) {
        return CompanyResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .industry(c.getIndustry())
                .description(c.getDescription())
                .website(c.getWebsite())
                .logoUrl(c.getLogoUrl())
                .location(c.getLocation())
                .verificationStatus(c.getVerificationStatus())
                .createdAt(c.getCreatedAt())
                .build();
    }
}