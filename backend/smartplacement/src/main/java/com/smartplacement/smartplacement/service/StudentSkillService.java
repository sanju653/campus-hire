package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.StudentSkillRequest;
import com.smartplacement.smartplacement.dto.StudentSkillResponse;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentSkill;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.StudentRepository;
import com.smartplacement.smartplacement.repository.StudentSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentSkillService {

    private final StudentSkillRepository skillRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public StudentSkillResponse addSkill(Long studentId, StudentSkillRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        String cleanSkillName = request.getSkillName().trim();

        // Prevent duplicate skills for the same student
        if (skillRepository.existsByStudentIdAndSkillNameIgnoreCase(studentId, cleanSkillName)) {
            throw new BadRequestException("Skill '" + cleanSkillName + "' is already added to your profile!");
        }

        StudentSkill skill = StudentSkill.builder()
                .student(student)
                .skillName(cleanSkillName)
                .proficiencyLevel(request.getProficiencyLevel())
                .build();

        StudentSkill savedSkill = skillRepository.save(skill);
        return mapToResponse(savedSkill);
    }

    @Transactional(readOnly = true)
    public List<StudentSkillResponse> getSkillsByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }

        return skillRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteSkill(Long studentId, Long skillId) {
        StudentSkill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));

        if (!skill.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This skill does not belong to student id: " + studentId);
        }

        skillRepository.delete(skill);
    }

    private StudentSkillResponse mapToResponse(StudentSkill s) {
        return StudentSkillResponse.builder()
                .id(s.getId())
                .studentId(s.getStudent().getId())
                .skillName(s.getSkillName())
                .proficiencyLevel(s.getProficiencyLevel())
                .createdAt(s.getCreatedAt())
                .build();
    }
}