package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.StudentExperienceRequest;
import com.smartplacement.smartplacement.dto.StudentExperienceResponse;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentExperience;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.StudentExperienceRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentExperienceService {

    private final StudentExperienceRepository experienceRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public StudentExperienceResponse addExperience(Long studentId, StudentExperienceRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        StudentExperience experience = StudentExperience.builder()
                .student(student)
                .companyName(request.getCompanyName())
                .roleTitle(request.getRoleTitle())
                .location(request.getLocation())
                .employmentType(request.getEmploymentType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isCurrent(request.getIsCurrent() != null ? request.getIsCurrent() : false)
                .description(request.getDescription())
                .build();

        return mapToResponse(experienceRepository.save(experience));
    }

    @Transactional(readOnly = true)
    public List<StudentExperienceResponse> getExperiencesByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return experienceRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentExperienceResponse updateExperience(Long studentId, Long experienceId, StudentExperienceRequest request) {
        StudentExperience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new ResourceNotFoundException("Experience", "id", experienceId));

        if (!experience.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This experience does not belong to student id: " + studentId);
        }

        experience.setCompanyName(request.getCompanyName());
        experience.setRoleTitle(request.getRoleTitle());
        experience.setLocation(request.getLocation());
        experience.setEmploymentType(request.getEmploymentType());
        experience.setStartDate(request.getStartDate());
        experience.setEndDate(request.getEndDate());
        experience.setIsCurrent(request.getIsCurrent() != null ? request.getIsCurrent() : false);
        experience.setDescription(request.getDescription());

        return mapToResponse(experienceRepository.save(experience));
    }

    @Transactional
    public void deleteExperience(Long studentId, Long experienceId) {
        StudentExperience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new ResourceNotFoundException("Experience", "id", experienceId));

        if (!experience.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This experience does not belong to student id: " + studentId);
        }

        experienceRepository.delete(experience);
    }

    private StudentExperienceResponse mapToResponse(StudentExperience e) {
        return StudentExperienceResponse.builder()
                .id(e.getId())
                .studentId(e.getStudent().getId())
                .companyName(e.getCompanyName())
                .roleTitle(e.getRoleTitle())
                .location(e.getLocation())
                .employmentType(e.getEmploymentType())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .isCurrent(e.getIsCurrent())
                .description(e.getDescription())
                .createdAt(e.getCreatedAt())
                .build();
    }
}