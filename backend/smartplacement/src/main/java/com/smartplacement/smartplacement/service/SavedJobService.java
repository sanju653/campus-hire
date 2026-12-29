package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.entity.Job;
import com.smartplacement.smartplacement.entity.SavedJob;
import com.smartplacement.smartplacement.entity.Student;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.SavedJobRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    @Transactional
    public boolean toggleBookmark(Long studentId, Long jobId) {
        Optional<SavedJob> existing = savedJobRepository.findByStudentIdAndJobId(studentId, jobId);
        if (existing.isPresent()) {
            savedJobRepository.delete(existing.get());
            return false;
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        savedJobRepository.save(SavedJob.builder().student(student).job(job).build());
        return true;
    }

    @Transactional(readOnly = true)
    public List<Long> getBookmarkedJobIds(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return savedJobRepository.findByStudentIdOrderBySavedAtDesc(studentId)
                .stream()
                .map(s -> s.getJob().getId())
                .collect(Collectors.toList());
    }
}
