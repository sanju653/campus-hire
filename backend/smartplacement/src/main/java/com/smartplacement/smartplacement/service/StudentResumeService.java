package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.StudentResumeResponse;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentResume;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.StudentRepository;
import com.smartplacement.smartplacement.repository.StudentResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentResumeService {

    private final StudentResumeRepository resumeRepository;
    private final StudentRepository studentRepository;

    @Value("${app.upload.dir:./uploads/resumes}")
    private String uploadDir;

    @Transactional
    public StudentResumeResponse uploadResume(Long studentId, String title, boolean isDefault, MultipartFile file) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        if (file.isEmpty()) {
            throw new BadRequestException("Uploaded file cannot be empty");
        }

        // Validate MIME type (only PDF allowed)
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new BadRequestException("Only PDF resumes are supported!");
        }

        try {
            // Ensure storage directory exists
            Path storagePath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(storagePath);

            // Generate unique file name to avoid collisions
            String originalFileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf";
            String savedFileName = UUID.randomUUID() + "_" + originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path targetLocation = storagePath.resolve(savedFileName);

            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // If this is set as default, remove default flag from previous resumes
            if (isDefault) {
                clearExistingDefault(studentId);
            }

            StudentResume resume = StudentResume.builder()
                    .student(student)
                    .resumeTitle(title != null && !title.isBlank() ? title.trim() : originalFileName)
                    .fileName(savedFileName)
                    .fileUrl("/api/v1/students/" + studentId + "/resumes/files/" + savedFileName)
                    .fileSize(file.getSize())
                    .isDefault(isDefault)
                    .build();

            return mapToResponse(resumeRepository.save(resume));

        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file: " + ex.getMessage(), ex);
        }
    }

    @Transactional(readOnly = true)
    public List<StudentResumeResponse> getResumesByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return resumeRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentResumeResponse setDefaultResume(Long studentId, Long resumeId) {
        StudentResume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        if (!resume.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("Resume does not belong to student id: " + studentId);
        }

        clearExistingDefault(studentId);
        resume.setIsDefault(true);

        return mapToResponse(resumeRepository.save(resume));
    }

    @Transactional
    public void deleteResume(Long studentId, Long resumeId) {
        StudentResume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        if (!resume.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("Resume does not belong to student id: " + studentId);
        }

        // Delete file from disk
        try {
            Path filePath = Paths.get(uploadDir).resolve(resume.getFileName()).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {}

        resumeRepository.delete(resume);
    }

    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File", "name", fileName);
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("File", "name", fileName);
        }
    }

    private void clearExistingDefault(Long studentId) {
        resumeRepository.findByStudentIdAndIsDefaultTrue(studentId).ifPresent(r -> {
            r.setIsDefault(false);
            resumeRepository.save(r);
        });
    }

    private StudentResumeResponse mapToResponse(StudentResume r) {
        return StudentResumeResponse.builder()
                .id(r.getId())
                .studentId(r.getStudent().getId())
                .resumeTitle(r.getResumeTitle())
                .fileName(r.getFileName())
                .fileUrl(r.getFileUrl())
                .fileSize(r.getFileSize())
                .isDefault(r.getIsDefault())
                .createdAt(r.getCreatedAt())
                .build();
    }
}