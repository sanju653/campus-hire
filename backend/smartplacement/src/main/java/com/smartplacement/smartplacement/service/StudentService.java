package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentSkillRepository skillRepository;
    private final StudentProjectRepository projectRepository;
    private final StudentExperienceRepository experienceRepository;
    private final StudentCertificationRepository certRepository;
    private final StudentSocialLinkRepository linkRepository;
    private final StudentResumeRepository resumeRepository;

    @Transactional//Makes a group of database operations run within one transaction (ALL or NONE)
    public StudentProfileResponse createProfile(StudentProfileRequest request) {
        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new BadRequestException("Roll number '" + request.getRollNumber() + "' already exists!");
        }
        // Fetch User and ensure user doesn't already have a student profile
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));
        if (studentRepository.findByUserId(user.getId()).isPresent()) {
            throw new BadRequestException("Student profile already exists for this user!");
        }

        Student student = mapToEntity(request);
        student.setUser(user);
        student.setProfileCompletionPercentage(calculateProfileCompletion(student));

        Student savedStudent = studentRepository.save(student);
        return mapToResponse(savedStudent);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfileById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        return mapToResponse(student);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfileByRollNumber(String rollNumber) {
        Student student = studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "rollNumber", rollNumber));
        return mapToResponse(student);
    }

    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentProfileResponse updateProfile(Long id, StudentProfileRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));

        // If roll number is changed, check for uniqueness
        if (!student.getRollNumber().equalsIgnoreCase(request.getRollNumber())
                && studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new BadRequestException("Roll number '" + request.getRollNumber() + "' is already in use!");
        }

        updateEntityFields(student, request);
        student.setProfileCompletionPercentage(calculateProfileCompletion(student));

        Student updatedStudent = studentRepository.save(student);
        return mapToResponse(updatedStudent);
    }

    // --- Business Logic: Profile Completion Calculation (FR-18) ---
    private int calculateProfileCompletion(Student student) {
        int score = 0;

        // Identification & Personal (25 points)
        if (student.getRollNumber() != null && !student.getRollNumber().isBlank()) score += 10;
        if (student.getDateOfBirth() != null) score += 5;
        if (student.getGender() != null) score += 5;
        if (student.getBio() != null && !student.getBio().isBlank()) score += 5;

        // Academic Basics (35 points)
        if (student.getCollegeName() != null && !student.getCollegeName().isBlank()) score += 10;
        if (student.getDepartment() != null && !student.getDepartment().isBlank()) score += 10;
        if (student.getDegree() != null && !student.getDegree().isBlank()) score += 5;
        if (student.getGraduationYear() != null) score += 5;
        if (student.getCurrentSemester() != null) score += 5;

        // Marks & Performance (30 points)
        if (student.getCgpa() != null && student.getCgpa() > 0) score += 10;
        if (student.getTenthPercentage() != null && student.getTenthPercentage() > 0) score += 10;
        if (student.getTwelfthPercentage() != null || student.getDiplomaPercentage() != null) score += 10;

        // Backlog Status (10 points)
        if (student.getActiveBacklogs() != null && student.getTotalBacklogs() != null) score += 10;

        return Math.min(score, 100);
    }

    // --- Entity <-> DTO Mappers ---
    private Student mapToEntity(StudentProfileRequest req) {
        return Student.builder()
                .rollNumber(req.getRollNumber().trim())
                .registrationNumber(req.getRegistrationNumber())
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .bio(req.getBio())
                .collegeName(req.getCollegeName())
                .department(req.getDepartment())
                .degree(req.getDegree())
                .graduationYear(req.getGraduationYear())
                .currentSemester(req.getCurrentSemester())
                .cgpa(req.getCgpa())
                .tenthPercentage(req.getTenthPercentage())
                .twelfthPercentage(req.getTwelfthPercentage())
                .diplomaPercentage(req.getDiplomaPercentage())
                .activeBacklogs(req.getActiveBacklogs() != null ? req.getActiveBacklogs() : 0)
                .totalBacklogs(req.getTotalBacklogs() != null ? req.getTotalBacklogs() : 0)
                .isPlaced(false)
                .build();
    }

    private void updateEntityFields(Student student, StudentProfileRequest req) {
        student.setRollNumber(req.getRollNumber().trim());
        student.setRegistrationNumber(req.getRegistrationNumber());
        student.setDateOfBirth(req.getDateOfBirth());
        student.setGender(req.getGender());
        student.setBio(req.getBio());
        student.setCollegeName(req.getCollegeName());
        student.setDepartment(req.getDepartment());
        student.setDegree(req.getDegree());
        student.setGraduationYear(req.getGraduationYear());
        student.setCurrentSemester(req.getCurrentSemester());
        student.setCgpa(req.getCgpa());
        student.setTenthPercentage(req.getTenthPercentage());
        student.setTwelfthPercentage(req.getTwelfthPercentage());
        student.setDiplomaPercentage(req.getDiplomaPercentage());
        if (req.getActiveBacklogs() != null) student.setActiveBacklogs(req.getActiveBacklogs());
        if (req.getTotalBacklogs() != null) student.setTotalBacklogs(req.getTotalBacklogs());
    }

    private StudentProfileResponse mapToResponse(Student s) {
        return StudentProfileResponse.builder()
                .id(s.getId())
                .userId(s.getUser() != null ? s.getUser().getId() : null)
                .firstName(s.getUser() != null ? s.getUser().getFirstName() : null)
                .lastName(s.getUser() != null ? s.getUser().getLastName() : null)
                .email(s.getUser() != null ? s.getUser().getEmail() : null)
                .phone(s.getUser() != null ? s.getUser().getPhone() : null)
                .rollNumber(s.getRollNumber())
                .registrationNumber(s.getRegistrationNumber())
                .dateOfBirth(s.getDateOfBirth())
                .gender(s.getGender())
                .bio(s.getBio())
                .collegeName(s.getCollegeName())
                .department(s.getDepartment())
                .degree(s.getDegree())
                .graduationYear(s.getGraduationYear())
                .currentSemester(s.getCurrentSemester())
                .cgpa(s.getCgpa())
                .tenthPercentage(s.getTenthPercentage())
                .twelfthPercentage(s.getTwelfthPercentage())
                .diplomaPercentage(s.getDiplomaPercentage())
                .activeBacklogs(s.getActiveBacklogs())
                .totalBacklogs(s.getTotalBacklogs())
                .isPlaced(s.getIsPlaced())
                .profileCompletionPercentage(s.getProfileCompletionPercentage())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfileByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "userId", userId));
        return mapToResponse(student);
    }

    @Transactional(readOnly = true)
    public StudentFullProfileResponse getFullProfile(Long studentId) {
        Student s = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        return buildFullProfile(s);
    }

    @Transactional(readOnly = true)
    public StudentFullProfileResponse getFullProfileByUserId(Long userId) {
        Student s = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "userId", userId));

        return buildFullProfile(s);
    }

    private StudentFullProfileResponse buildFullProfile(Student s) {
        Long studentId = s.getId();

        // 1. Fetch skills
        List<StudentSkillResponse> skills = skillRepository.findByStudentId(studentId).stream()
                .map(sk -> StudentSkillResponse.builder()
                        .id(sk.getId())
                        .studentId(studentId)
                        .skillName(sk.getSkillName())
                        .proficiencyLevel(sk.getProficiencyLevel())
                        .createdAt(sk.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 2. Fetch projects
        List<StudentProjectResponse> projects = projectRepository.findByStudentId(studentId).stream()
                .map(p -> StudentProjectResponse.builder()
                        .id(p.getId())
                        .studentId(studentId)
                        .title(p.getTitle())
                        .description(p.getDescription())
                        .techStack(p.getTechStack())
                        .githubUrl(p.getGithubUrl())
                        .liveUrl(p.getLiveUrl())
                        .startDate(p.getStartDate())
                        .endDate(p.getEndDate())
                        .isOngoing(p.getIsOngoing())
                        .createdAt(p.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 3. Fetch experiences
        List<StudentExperienceResponse> experiences = experienceRepository.findByStudentId(studentId).stream()
                .map(e -> StudentExperienceResponse.builder()
                        .id(e.getId())
                        .studentId(studentId)
                        .companyName(e.getCompanyName())
                        .roleTitle(e.getRoleTitle())
                        .location(e.getLocation())
                        .employmentType(e.getEmploymentType())
                        .startDate(e.getStartDate())
                        .endDate(e.getEndDate())
                        .isCurrent(e.getIsCurrent())
                        .description(e.getDescription())
                        .createdAt(e.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 4. Fetch certifications
        List<StudentCertificationResponse> certs = certRepository.findByStudentId(studentId).stream()
                .map(c -> StudentCertificationResponse.builder()
                        .id(c.getId())
                        .studentId(studentId)
                        .certificateName(c.getCertificateName())
                        .issuingOrganization(c.getIssuingOrganization())
                        .issueDate(c.getIssueDate())
                        .expirationDate(c.getExpirationDate())
                        .credentialId(c.getCredentialId())
                        .credentialUrl(c.getCredentialUrl())
                        .createdAt(c.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 5. Fetch social links
        List<StudentSocialLinkResponse> links = linkRepository.findByStudentId(studentId).stream()
                .map(l -> StudentSocialLinkResponse.builder()
                        .id(l.getId())
                        .studentId(studentId)
                        .platform(l.getPlatform())
                        .url(l.getUrl())
                        .build())
                .collect(Collectors.toList());

        // 6. Fetch resumes
        List<StudentResumeResponse> resumes = resumeRepository.findByStudentId(studentId).stream()
                .map(r -> StudentResumeResponse.builder()
                        .id(r.getId())
                        .studentId(studentId)
                        .resumeTitle(r.getResumeTitle())
                        .fileName(r.getFileName())
                        .fileUrl(r.getFileUrl())
                        .fileSize(r.getFileSize())
                        .isDefault(r.getIsDefault())
                        .createdAt(r.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        StudentResumeResponse defaultResume = resumes.stream()
                .filter(StudentResumeResponse::getIsDefault)
                .findFirst()
                .orElse(null);

        return StudentFullProfileResponse.builder()
                .id(s.getId())
                .userId(s.getUser() != null ? s.getUser().getId() : null)
                .firstName(s.getUser() != null ? s.getUser().getFirstName() : null)
                .lastName(s.getUser() != null ? s.getUser().getLastName() : null)
                .email(s.getUser() != null ? s.getUser().getEmail() : null)
                .phone(s.getUser() != null ? s.getUser().getPhone() : null)
                .rollNumber(s.getRollNumber())
                .registrationNumber(s.getRegistrationNumber())
                .dateOfBirth(s.getDateOfBirth())
                .gender(s.getGender())
                .bio(s.getBio())
                .collegeName(s.getCollegeName())
                .department(s.getDepartment())
                .degree(s.getDegree())
                .graduationYear(s.getGraduationYear())
                .currentSemester(s.getCurrentSemester())
                .cgpa(s.getCgpa())
                .tenthPercentage(s.getTenthPercentage())
                .twelfthPercentage(s.getTwelfthPercentage())
                .diplomaPercentage(s.getDiplomaPercentage())
                .activeBacklogs(s.getActiveBacklogs())
                .totalBacklogs(s.getTotalBacklogs())
                .isPlaced(s.getIsPlaced())
                .profileCompletionPercentage(s.getProfileCompletionPercentage())
                .skills(skills)
                .projects(projects)
                .experiences(experiences)
                .certifications(certs)
                .socialLinks(links)
                .resumes(resumes)
                .defaultResume(defaultResume)
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}