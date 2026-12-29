package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.StudentCertificationRequest;
import com.smartplacement.smartplacement.dto.StudentCertificationResponse;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentCertification;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.StudentCertificationRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentCertificationService {

    private final StudentCertificationRepository certRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public StudentCertificationResponse addCertification(Long studentId, StudentCertificationRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        StudentCertification cert = StudentCertification.builder()
                .student(student)
                .certificateName(request.getCertificateName())
                .issuingOrganization(request.getIssuingOrganization())
                .issueDate(request.getIssueDate())
                .expirationDate(request.getExpirationDate())
                .credentialId(request.getCredentialId())
                .credentialUrl(request.getCredentialUrl())
                .build();

        return mapToResponse(certRepository.save(cert));
    }

    @Transactional(readOnly = true)
    public List<StudentCertificationResponse> getCertificationsByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return certRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentCertificationResponse updateCertification(Long studentId, Long certId, StudentCertificationRequest request) {
        StudentCertification cert = certRepository.findById(certId)
                .orElseThrow(() -> new ResourceNotFoundException("Certification", "id", certId));

        if (!cert.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This certification does not belong to student id: " + studentId);
        }

        cert.setCertificateName(request.getCertificateName());
        cert.setIssuingOrganization(request.getIssuingOrganization());
        cert.setIssueDate(request.getIssueDate());
        cert.setExpirationDate(request.getExpirationDate());
        cert.setCredentialId(request.getCredentialId());
        cert.setCredentialUrl(request.getCredentialUrl());

        return mapToResponse(certRepository.save(cert));
    }

    @Transactional
    public void deleteCertification(Long studentId, Long certId) {
        StudentCertification cert = certRepository.findById(certId)
                .orElseThrow(() -> new ResourceNotFoundException("Certification", "id", certId));

        if (!cert.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This certification does not belong to student id: " + studentId);
        }

        certRepository.delete(cert);
    }

    private StudentCertificationResponse mapToResponse(StudentCertification c) {
        return StudentCertificationResponse.builder()
                .id(c.getId())
                .studentId(c.getStudent().getId())
                .certificateName(c.getCertificateName())
                .issuingOrganization(c.getIssuingOrganization())
                .issueDate(c.getIssueDate())
                .expirationDate(c.getExpirationDate())
                .credentialId(c.getCredentialId())
                .credentialUrl(c.getCredentialUrl())
                .createdAt(c.getCreatedAt())
                .build();
    }
}