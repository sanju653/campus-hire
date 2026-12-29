package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.StudentProjectRequest;
import com.smartplacement.smartplacement.dto.StudentProjectResponse;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentProject;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.StudentProjectRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentProjectService {

    private final StudentProjectRepository projectRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public StudentProjectResponse addProject(Long studentId, StudentProjectRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        StudentProject project = StudentProject.builder()
                .student(student)
                .title(request.getTitle())
                .description(request.getDescription())
                .techStack(request.getTechStack())
                .githubUrl(request.getGithubUrl())
                .liveUrl(request.getLiveUrl())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isOngoing(request.getIsOngoing() != null ? request.getIsOngoing() : false)
                .build();

        return mapToResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<StudentProjectResponse> getProjectsByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return projectRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentProjectResponse updateProject(Long studentId, Long projectId, StudentProjectRequest request) {
        StudentProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        if (!project.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This project does not belong to student id: " + studentId);
        }

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setTechStack(request.getTechStack());
        project.setGithubUrl(request.getGithubUrl());
        project.setLiveUrl(request.getLiveUrl());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setIsOngoing(request.getIsOngoing() != null ? request.getIsOngoing() : false);

        return mapToResponse(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long studentId, Long projectId) {
        StudentProject project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        if (!project.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This project does not belong to student id: " + studentId);
        }

        projectRepository.delete(project);
    }

    private StudentProjectResponse mapToResponse(StudentProject p) {
        return StudentProjectResponse.builder()
                .id(p.getId())
                .studentId(p.getStudent().getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .techStack(p.getTechStack())
                .githubUrl(p.getGithubUrl())
                .liveUrl(p.getLiveUrl())
                .startDate(p.getStartDate())
                .endDate(p.getEndDate())
                .isOngoing(p.getIsOngoing())
                .createdAt(p.getCreatedAt())
                .build();
    }
}