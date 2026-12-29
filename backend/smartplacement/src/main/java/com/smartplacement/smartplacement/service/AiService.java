package com.smartplacement.smartplacement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartplacement.smartplacement.dto.InterviewPrepResponse;
import com.smartplacement.smartplacement.dto.ResumeAnalysisResponse;
import com.smartplacement.smartplacement.dto.SkillGapResponse;
import com.smartplacement.smartplacement.dto.SkillGapResponse.WeeklyRoadmap;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.JobRepository;
import com.smartplacement.smartplacement.repository.StudentRepository;
import com.smartplacement.smartplacement.repository.StudentResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final GeminiService geminiService;
    private final PdfTextExtractorService pdfTextExtractor;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final StudentResumeRepository resumeRepository;
    private final ObjectMapper objectMapper=new ObjectMapper();

    @Value("${app.upload.dir:./uploads/resumes}")
    private String uploadDir;

    // 1. Dynamic ATS Resume Analyzer (FR-99 to FR-103)
    public ResumeAnalysisResponse analyzeResumeForJob(Long studentId, Long jobId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        // Get student's default resume
        StudentResume resume = resumeRepository.findByStudentIdAndIsDefaultTrue(studentId)
                .orElseThrow(() -> new BadRequestException("No default resume found for student. Please upload a resume first!"));

        // Extract plain text from the uploaded PDF
        Path filePath = Paths.get(uploadDir).resolve(resume.getFileName()).normalize();
        String resumeText = pdfTextExtractor.extractTextFromPdf(filePath.toString());

        // Construct Prompt for Gemini
        String prompt = """
            You are a Senior Technical Recruiter and Applicant Tracking System (ATS) expert.
            Analyze the following candidate resume text against the target job posting.
            
            Target Job Title: %s
            Company: %s
            Job Description: %s
            Responsibilities: %s
            Required Skills: %s
            
            Candidate Resume Text:
            \"\"\"
            %s
            \"\"\"
            
            Respond strictly in valid JSON matching this schema:
            {
              "atsScore": integer (0 to 100),
              "overallSummary": "2-3 sentence overview of candidate suitability for this specific role",
              "detectedSkills": ["skill1", "skill2"],
              "missingCriticalKeywords": ["keyword1", "keyword2"],
              "strengths": ["strength1", "strength2"],
              "bulletPointSuggestions": ["concrete suggestion 1", "concrete suggestion 2"]
            }
            """.formatted(
                job.getTitle(),
                job.getCompany().getName(),
                job.getDescription(),
                job.getResponsibilities(),
                job.getRequiredSkills().stream().map(JobSkill::getSkillName).collect(Collectors.joining(", ")),
                resumeText
        );

        try {
            String jsonResponse = geminiService.generateJsonResponse(prompt);
            return objectMapper.readValue(jsonResponse, ResumeAnalysisResponse.class);
        } catch (Exception e) {
            log.warn("Gemini call unavailable. Running Dynamic Heuristic ATS Engine tailored to Job #{} and Student #{}.", jobId, studentId);
            return computeDynamicAtsAnalysis(student, job, resumeText);
        }
    }

    // --- Dynamic Heuristic ATS Engine (Tailored to Job & Resume) ---
    private ResumeAnalysisResponse computeDynamicAtsAnalysis(Student student, Job job, String resumeText) {
        String lowerResume = resumeText.toLowerCase();

        List<String> requiredSkills = job.getRequiredSkills().stream()
                .map(JobSkill::getSkillName)
                .collect(Collectors.toList());

        List<String> detectedSkills = new ArrayList<>();
        List<String> missingKeywords = new ArrayList<>();

        for (String skill : requiredSkills) {
            if (lowerResume.contains(skill.toLowerCase())) {
                detectedSkills.add(skill);
            } else {
                missingKeywords.add(skill);
            }
        }

        // Calculate dynamic ATS Score
        int totalSkills = Math.max(requiredSkills.size(), 1);
        double skillMatchRatio = (double) detectedSkills.size() / totalSkills;

        // 70% weight on skills match, 30% weight on CGPA/academic baseline
        double cgpaFactor = (student.getCgpa() != null ? student.getCgpa() / 10.0 : 0.7);
        int atsScore = (int) Math.round((skillMatchRatio * 70.0) + (cgpaFactor * 30.0));
        atsScore = Math.min(Math.max(atsScore, 35), 98); // Clamp between 35% and 98%

        // Dynamic summary
        String summary = String.format(
                "Candidate shows %d%% alignment with the %s position at %s. Found %d of %d required technical competencies in the resume.",
                atsScore, job.getTitle(), job.getCompany().getName(), detectedSkills.size(), totalSkills
        );

        // Dynamic strengths
        List<String> strengths = new ArrayList<>();
        if (!detectedSkills.isEmpty()) {
            strengths.add("Matches key role requirements: " + String.join(", ", detectedSkills));
        }
        if (student.getCgpa() != null && student.getCgpa() >= 8.0) {
            strengths.add(String.format("Strong academic credentials (CGPA: %.2f) with zero active backlogs.", student.getCgpa()));
        }
        if (student.getProjects() != null && !student.getProjects().isEmpty()) {
            strengths.add(String.format("Portfolio showcases %d technical project(s) demonstrating applied problem solving.", student.getProjects().size()));
        }

        // Dynamic suggestions based on what is ACTUALLY missing
        List<String> suggestions = new ArrayList<>();
        for (String missing : missingKeywords) {
            suggestions.add("Add practical examples or coursework mentioning '" + missing + "' to increase ATS keyword density.");
        }
        suggestions.add("Quantify project impact with metrics (e.g. 'Improved execution speed by 30%' or 'Handled 500+ requests/sec').");

        return ResumeAnalysisResponse.builder()
                .atsScore(atsScore)
                .overallSummary(summary)
                .detectedSkills(detectedSkills)
                .missingCriticalKeywords(missingKeywords)
                .strengths(strengths)
                .bulletPointSuggestions(suggestions)
                .build();
    }

    // 2. Dynamic Skill-Gap Analyzer & Learning Roadmap (FR-109 to FR-113)
    public SkillGapResponse generateSkillGapAndRoadmap(Long studentId, String targetRole) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        List<String> studentSkills = student.getSkills().stream()
                .map(StudentSkill::getSkillName)
                .collect(Collectors.toList());

        String prompt = """
            You are a Technical Career Coach. A student targeting role: "%s".
            Current skills: [%s].
            
            Construct a structured 4-week learning roadmap strictly in JSON:
            {
              "targetRole": "%s",
              "matchPercentage": integer (0 to 100),
              "acquiredSkills": ["skill1"],
              "missingSkills": ["missingSkill1"],
              "roadmap": [
                {
                  "week": "Week 1: Title",
                  "goal": "Week goal",
                  "topicsToLearn": ["topic1", "topic2"],
                  "recommendedProjects": ["project idea"]
                }
              ]
            }
            """.formatted(targetRole, String.join(", ", studentSkills), targetRole);

        try {
            String jsonResponse = geminiService.generateJsonResponse(prompt);
            return objectMapper.readValue(jsonResponse, SkillGapResponse.class);
        } catch (Exception e) {
            log.warn("Gemini call unavailable. Generating dynamic roadmap for role: {}", targetRole);
            return computeDynamicRoadmap(studentSkills, targetRole);
        }
    }

    private SkillGapResponse computeDynamicRoadmap(List<String> studentSkills, String targetRole) {
        List<String> benchmarkSkills = getBenchmarkSkillsForRole(targetRole);

        List<String> acquired = studentSkills.stream()
                .filter(s -> benchmarkSkills.stream().anyMatch(b -> b.equalsIgnoreCase(s)))
                .collect(Collectors.toList());

        List<String> missing = benchmarkSkills.stream()
                .filter(b -> studentSkills.stream().noneMatch(s -> s.equalsIgnoreCase(b)))
                .collect(Collectors.toList());

        int matchPct = benchmarkSkills.isEmpty() ? 50 : (int) Math.round(((double) acquired.size() / benchmarkSkills.size()) * 100);

        List<WeeklyRoadmap> roadmap = new ArrayList<>();
        roadmap.add(WeeklyRoadmap.builder()
                .week("Week 1: Core Fundamentals & Framework Foundations")
                .goal("Strengthen core language features and master architectural design patterns for " + targetRole)
                .topicsToLearn(List.of("Object-Oriented Design Principles", "RESTful API Best Practices", "Database Normalization & Query Tuning"))
                .recommendedProjects(List.of("Build a full-fledged CRUD REST API with unit test coverage"))
                .build());

        roadmap.add(WeeklyRoadmap.builder()
                .week("Week 2: Advanced Topics & " + (!missing.isEmpty() ? missing.get(0) : "System Architecture"))
                .goal("Deep dive into " + (!missing.isEmpty() ? missing.get(0) : "asynchronous processing"))
                .topicsToLearn(missing.isEmpty() ? List.of("Caching Strategies", "Redis Integration") : List.of("Core concepts of " + missing.get(0), "Integration & Configuration"))
                .recommendedProjects(List.of("Add asynchronous job queues or caching layer to your Week 1 project"))
                .build());

        roadmap.add(WeeklyRoadmap.builder()
                .week("Week 3: Containerization & Cloud Deployment")
                .goal("Package your services into Docker containers and set up automated build pipelines")
                .topicsToLearn(List.of("Docker & Multi-Stage Builds", "Docker Compose Orchestration", "CI/CD with GitHub Actions"))
                .recommendedProjects(List.of("Dockerize the entire stack and deploy to a cloud instance (AWS/Render)"))
                .build());

        roadmap.add(WeeklyRoadmap.builder()
                .week("Week 4: Mock Interview Drills & Production Readiness")
                .goal("Prepare for live coding challenges, system design, and behavioral questions")
                .topicsToLearn(List.of("High-level Architecture Design", "Time & Space Complexity Optimization", "Common Interview Pitfalls"))
                .recommendedProjects(List.of("Complete 15 LeetCode medium questions and conduct a peer mock interview"))
                .build());

        return SkillGapResponse.builder()
                .targetRole(targetRole)
                .matchPercentage(matchPct)
                .acquiredSkills(acquired)
                .missingSkills(missing)
                .roadmap(roadmap)
                .build();
    }

    private List<String> getBenchmarkSkillsForRole(String role) {
        String lower = role.toLowerCase();
        if (lower.contains("data") || lower.contains("ai") || lower.contains("machine")) {
            return List.of("Python", "Pandas", "NumPy", "SQL", "Scikit-Learn", "Machine Learning", "Tableau");
        } else if (lower.contains("frontend") || lower.contains("react") || lower.contains("web")) {
            return List.of("JavaScript", "TypeScript", "React", "HTML5", "CSS3", "Tailwind CSS", "Redux");
        } else if (lower.contains("devops") || lower.contains("cloud")) {
            return List.of("Linux", "Docker", "Kubernetes", "AWS", "Terraform", "CI/CD", "Bash");
        } else {
            return List.of("Java", "Spring Boot", "MySQL", "Docker", "REST APIs", "Microservices", "Git");
        }
    }
    // 3. AI Mock Interview Question Generator (FR-130)
    public InterviewPrepResponse generateInterviewQuestions(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        String requiredSkills = job.getRequiredSkills().stream()
                .map(JobSkill::getSkillName)
                .collect(Collectors.joining(", "));

        String prompt = """
            You are a Principal Engineer and Lead Technical Interviewer at %s.
            Generate a targeted mock interview preparation kit for the role: "%s".
            
            Job Details:
            - Description: %s
            - Responsibilities: %s
            - Required Skills: %s
            
            Generate 4 Technical Questions, 3 Behavioral Questions, and 2 Scenario/Design Questions.
            Respond strictly in valid JSON matching this schema:
            {
              "jobId": %d,
              "jobTitle": "%s",
              "companyName": "%s",
              "technicalQuestions": [
                {
                  "question": "technical question text",
                  "category": "e.g. Concurrency or Database",
                  "difficulty": "MEDIUM",
                  "idealAnswerPoints": "key points candidate must cover"
                }
              ],
              "behavioralQuestions": [
                {
                  "question": "behavioral question text",
                  "category": "Conflict / Teamwork",
                  "difficulty": "EASY",
                  "idealAnswerPoints": "how to answer using STAR method"
                }
              ],
              "scenarioQuestions": [
                {
                  "question": "real-world scenario question text",
                  "category": "Architecture / Problem Solving",
                  "difficulty": "HARD",
                  "idealAnswerPoints": "recommended approach and trade-offs"
                }
              ]
            }
            """.formatted(
                job.getCompany().getName(),
                job.getTitle(),
                job.getDescription(),
                job.getResponsibilities(),
                requiredSkills,
                job.getId(),
                job.getTitle(),
                job.getCompany().getName()
        );

        String jsonResponse = geminiService.generateJsonResponse(prompt);

        try {
            return objectMapper.readValue(jsonResponse, InterviewPrepResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI Interview Preparation response: " + e.getMessage(), e);
        }
    }
}