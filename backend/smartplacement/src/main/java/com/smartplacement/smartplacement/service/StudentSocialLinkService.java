package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.StudentSocialLinkRequest;
import com.smartplacement.smartplacement.dto.StudentSocialLinkResponse;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.entity.StudentSocialLink;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.StudentRepository;
import com.smartplacement.smartplacement.repository.StudentSocialLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentSocialLinkService {

    private final StudentSocialLinkRepository linkRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public StudentSocialLinkResponse addOrUpdateLink(Long studentId, StudentSocialLinkRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        // If the platform link already exists for this student, update it instead of throwing error
        List<StudentSocialLink> existingLinks = linkRepository.findByStudentId(studentId);
        Optional<StudentSocialLink> match = existingLinks.stream()
                .filter(l -> l.getPlatform() == request.getPlatform())
                .findFirst();

        StudentSocialLink link;
        if (match.isPresent()) {
            link = match.get();
            link.setUrl(request.getUrl().trim());
        } else {
            link = StudentSocialLink.builder()
                    .student(student)
                    .platform(request.getPlatform())
                    .url(request.getUrl().trim())
                    .build();
        }

        return mapToResponse(linkRepository.save(link));
    }

    @Transactional(readOnly = true)
    public List<StudentSocialLinkResponse> getLinksByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return linkRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteLink(Long studentId, Long linkId) {
        StudentSocialLink link = linkRepository.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("SocialLink", "id", linkId));

        if (!link.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("This link does not belong to student id: " + studentId);
        }

        linkRepository.delete(link);
    }

    private StudentSocialLinkResponse mapToResponse(StudentSocialLink l) {
        return StudentSocialLinkResponse.builder()
                .id(l.getId())
                .studentId(l.getStudent().getId())
                .platform(l.getPlatform())
                .url(l.getUrl())
                .build();
    }
}