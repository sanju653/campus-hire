package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.service.PlacementDriveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/drives")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlacementDriveController {

    private final PlacementDriveService driveService;

    // 1. TPO creates a placement drive
    @PostMapping
    @PreAuthorize("hasAnyRole('TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<PlacementDriveResponse>> createDrive(
            @Valid @RequestBody PlacementDriveRequest request) {
        PlacementDriveResponse response = driveService.createDrive(request);
        return new ResponseEntity<>(
                ApiResponse.success("Placement drive created successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Student views open drives
    @GetMapping("/open")
    public ResponseEntity<ApiResponse<List<PlacementDriveResponse>>> getOpenDrives() {
        List<PlacementDriveResponse> drives = driveService.getOpenDrives();
        return ResponseEntity.ok(ApiResponse.success("Open placement drives retrieved", drives));
    }

    // 3. View Drive details
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlacementDriveResponse>> getDriveById(@PathVariable Long id) {
        PlacementDriveResponse response = driveService.getDriveById(id);
        return ResponseEntity.ok(ApiResponse.success("Placement drive details retrieved", response));
    }

    // 4. Student registers for drive & gets Digital QR Admit Pass (FR-56 & FR-147)
    @PostMapping("/{driveId}/register/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<DriveRegistrationResponse>> registerForDrive(
            @PathVariable Long driveId,
            @PathVariable Long studentId) {
        DriveRegistrationResponse response = driveService.registerForDrive(driveId, studentId);
        return new ResponseEntity<>(
                ApiResponse.success("Registered for drive! Digital Admit Pass generated.", response),
                HttpStatus.CREATED
        );
    }

    // 5. Gate Check-In: Scan QR code token (FR-147)
    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<DriveAttendanceResponse>> checkInStudent(
            @Valid @RequestBody DriveCheckInRequest request) {
        DriveAttendanceResponse response = driveService.checkInStudent(request);
        return ResponseEntity.ok(ApiResponse.success("Attendance verified & checked in successfully!", response));
    }
}