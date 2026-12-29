package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.RecruiterRequest;
import com.smartplacement.smartplacement.dto.RecruiterResponse;
import com.smartplacement.smartplacement.entity.Company;
import com.smartplacement.smartplacement.entity.Recruiter;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.CompanyRepository;
import com.smartplacement.smartplacement.repository.RecruiterRepository;
import com.smartplacement.smartplacement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;

    @Transactional
    public RecruiterResponse onboardRecruiter(RecruiterRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", request.getCompanyId()));

        // Ensure user is not already registered as a recruiter
        if (recruiterRepository.findByUserId(user.getId()).isPresent()) {
            throw new BadRequestException("Recruiter profile already exists for user ID: " + user.getId());
        }

        Recruiter recruiter = Recruiter.builder()
                .user(user)
                .company(company)
                .designation(request.getDesignation())
                .build();

        return mapToResponse(recruiterRepository.save(recruiter));
    }

    @Transactional(readOnly = true)
    public RecruiterResponse getRecruiterById(Long id) {
        Recruiter recruiter = recruiterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter", "id", id));
        return mapToResponse(recruiter);
    }

    @Transactional(readOnly = true)
    public RecruiterResponse getRecruiterByUserId(Long userId) {
        Recruiter recruiter = recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter", "userId", userId));
        return mapToResponse(recruiter);
    }

    @Transactional(readOnly = true)
    public List<RecruiterResponse> getRecruitersByCompany(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
        return recruiterRepository.findByCompanyId(companyId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RecruiterResponse mapToResponse(Recruiter r) {
        return RecruiterResponse.builder()
                .id(r.getId())
                .userId(r.getUser().getId())
                .firstName(r.getUser().getFirstName())
                .lastName(r.getUser().getLastName())
                .email(r.getUser().getEmail())
                .phone(r.getUser().getPhone())
                .companyId(r.getCompany().getId())
                .companyName(r.getCompany().getName())
                .designation(r.getDesignation())
                .createdAt(r.getCreatedAt())
                .build();
    }
}