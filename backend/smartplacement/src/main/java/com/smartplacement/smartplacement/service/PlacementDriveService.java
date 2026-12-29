package com.smartplacement.smartplacement.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.entity.PlacementDrive.DriveStatus;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final DriveRegistrationRepository registrationRepository;
    private final DriveAttendanceRepository attendanceRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;

    // 1. TPO creates a Placement Drive
    @Transactional
    public PlacementDriveResponse createDrive(PlacementDriveRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", request.getCompanyId()));

        Set<Job> jobs = new HashSet<>();
        if (request.getJobIds() != null && !request.getJobIds().isEmpty()) {
            jobs.addAll(jobRepository.findAllById(request.getJobIds()));
        }

        PlacementDrive drive = PlacementDrive.builder()
                .title(request.getTitle())
                .company(company)
                .description(request.getDescription())
                .driveDate(request.getDriveDate())
                .venue(request.getVenue())
                .registrationDeadline(request.getRegistrationDeadline())
                .status(DriveStatus.REGISTRATION_OPEN)
                .instructions(request.getInstructions())
                .jobs(jobs)
                .build();

        return mapToDriveResponse(driveRepository.save(drive));
    }

    // 2. Active Drives open for registration (Student Feed)
    @Transactional(readOnly = true)
    public List<PlacementDriveResponse> getOpenDrives() {
        return driveRepository.findByStatusAndRegistrationDeadlineAfterOrderByDriveDateAsc(
                        DriveStatus.REGISTRATION_OPEN, LocalDateTime.now())
                .stream()
                .map(this::mapToDriveResponse)
                .collect(Collectors.toList());
    }

    // 3. Get Drive by ID
    @Transactional(readOnly = true)
    public PlacementDriveResponse getDriveById(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", "id", id));
        return mapToDriveResponse(drive);
    }

    // 4. Student Registers for Drive -> Generates Digital Admit Pass with QR Code (FR-56 & FR-147)
    @Transactional
    public DriveRegistrationResponse registerForDrive(Long driveId, Long studentId) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", "id", driveId));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        if (drive.getStatus() != DriveStatus.REGISTRATION_OPEN) {
            throw new BadRequestException("Registrations are closed for this drive (Status: " + drive.getStatus() + ")");
        }

        if (drive.getRegistrationDeadline().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Registration deadline for this drive has passed!");
        }

        if (registrationRepository.existsByDriveIdAndStudentId(driveId, studentId)) {
            throw new BadRequestException("You have already registered for this placement drive!");
        }

        // Generate unique ticket token (UUID)
        String ticketToken = "DRIVE-" + driveId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        DriveRegistration registration = DriveRegistration.builder()
                .drive(drive)
                .student(student)
                .ticketToken(ticketToken)
                .build();

        DriveRegistration saved = registrationRepository.save(registration);

        // Generate QR code image in Base64
        String qrBase64 = generateQrCodeBase64(ticketToken);

        String studentName = student.getUser() != null ? student.getUser().getFirstName() + " " + student.getUser().getLastName() : "Student";

        return DriveRegistrationResponse.builder()
                .registrationId(saved.getId())
                .driveId(drive.getId())
                .driveTitle(drive.getTitle())
                .companyName(drive.getCompany().getName())
                .driveDate(drive.getDriveDate())
                .venue(drive.getVenue())
                .instructions(drive.getInstructions())
                .studentId(student.getId())
                .studentName(studentName)
                .rollNumber(student.getRollNumber())
                .department(student.getDepartment())
                .ticketToken(ticketToken)
                .qrCodeBase64(qrBase64)
                .registeredAt(saved.getRegisteredAt())
                .build();
    }

    // 5. Gate Check-In: Scan QR code & record Attendance (FR-147)
    @Transactional
    public DriveAttendanceResponse checkInStudent(DriveCheckInRequest request) {
        DriveRegistration registration = registrationRepository.findByTicketToken(request.getTicketToken().trim())
                .orElseThrow(() -> new BadRequestException("Invalid QR Code: No registration found for token: " + request.getTicketToken()));

        // Prevent duplicate check-in
        if (attendanceRepository.existsByRegistrationId(registration.getId())) {
            throw new BadRequestException("Student has ALREADY checked in for this drive!");
        }

        DriveAttendance attendance = DriveAttendance.builder()
                .registration(registration)
                .scannedBy(request.getScannedBy() != null ? request.getScannedBy() : "Gate Volunteer")
                .remarks(request.getRemarks() != null ? request.getRemarks() : "Entry Verified")
                .build();

        DriveAttendance saved = attendanceRepository.save(attendance);

        Student s = registration.getStudent();
        String studentName = s.getUser() != null ? s.getUser().getFirstName() + " " + s.getUser().getLastName() : "Unknown";

        return DriveAttendanceResponse.builder()
                .attendanceId(saved.getId())
                .studentId(s.getId())
                .studentName(studentName)
                .rollNumber(s.getRollNumber())
                .department(s.getDepartment())
                .driveTitle(registration.getDrive().getTitle())
                .checkedInAt(saved.getCheckedInAt())
                .scannedBy(saved.getScannedBy())
                .remarks(saved.getRemarks())
                .build();
    }

    // Helper: Generate QR Code as Base64 image
    private String generateQrCodeBase64(String text) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 250, 250);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            return null; // Fallback to token if ZXing is not on classpath
        }
    }

    private PlacementDriveResponse mapToDriveResponse(PlacementDrive d) {
        return PlacementDriveResponse.builder()
                .id(d.getId())
                .title(d.getTitle())
                .companyId(d.getCompany().getId())
                .companyName(d.getCompany().getName())
                .companyLogoUrl(d.getCompany().getLogoUrl())
                .description(d.getDescription())
                .driveDate(d.getDriveDate())
                .venue(d.getVenue())
                .registrationDeadline(d.getRegistrationDeadline())
                .status(d.getStatus())
                .instructions(d.getInstructions())
                .registeredCount(registrationRepository.countByDriveId(d.getId()))
                .attendedCount(attendanceRepository.countByRegistrationDriveId(d.getId()))
                .createdAt(d.getCreatedAt())
                .build();
    }
}