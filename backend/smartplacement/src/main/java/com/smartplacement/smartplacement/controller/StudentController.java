package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentFullProfileResponse;
import com.smartplacement.smartplacement.dto.StudentProfileRequest;
import com.smartplacement.smartplacement.dto.StudentProfileResponse;
import com.smartplacement.smartplacement.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allows testing from frontend or Postman without CORS blocks
public class StudentController {

    private final StudentService studentService;

    // 1. Create Student Profile
    @PostMapping
    public ResponseEntity<ApiResponse<StudentProfileResponse>> createProfile(
            @Valid @RequestBody StudentProfileRequest request) {
        StudentProfileResponse response = studentService.createProfile(request);
        return new ResponseEntity<>(
                ApiResponse.success("Student profile created successfully", response),
                HttpStatus.CREATED
        );
    }
    //ResponseEntity<>:represents the entire HTTP response that your API sends to the client.
    // HTTP status code (200, 201, 400, 404, etc.)
    //Response body (data/message/object)
    //HTTP headers
    //ResponseEntity.ok() is a shortcut for creating an HTTP 200 OK response.

    // 2. Get Student Profile by Student ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfileById(@PathVariable Long id) {
        StudentProfileResponse response = studentService.getProfileById(id);
        return ResponseEntity.ok(ApiResponse.success("Student profile fetched successfully", response));
    }

    // 3. Get Student Profile by User ID (Useful after login)
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfileByUserId(@PathVariable Long userId) {
        StudentProfileResponse response = studentService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Student profile fetched successfully", response));
    }

    // 4. Get Student Profile by Roll Number
    @GetMapping("/roll/{rollNumber}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfileByRollNumber(@PathVariable String rollNumber) {
        StudentProfileResponse response = studentService.getProfileByRollNumber(rollNumber);
        return ResponseEntity.ok(ApiResponse.success("Student profile fetched successfully", response));
    }

    // 5. Get All Students (For TPO / Admin view)
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentProfileResponse>>> getAllStudents() {
        List<StudentProfileResponse> students = studentService.getAllStudents();
        return ResponseEntity.ok(ApiResponse.success("All students fetched successfully", students));
    }

    // 6. Update Student Profile
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody StudentProfileRequest request) {
        StudentProfileResponse response = studentService.updateProfile(id, request);
        return ResponseEntity.ok(ApiResponse.success("Student profile updated successfully", response));
    }

    // 7. Get Complete Full Profile by Student ID
    @GetMapping("/{id}/full-profile")
    public ResponseEntity<ApiResponse<StudentFullProfileResponse>> getFullProfile(@PathVariable Long id) {
        StudentFullProfileResponse response = studentService.getFullProfile(id);
        return ResponseEntity.ok(ApiResponse.success("Full profile retrieved successfully", response));
    }

    // 8. Get Complete Full Profile by User ID (Useful after user logs in)
    @GetMapping("/user/{userId}/full-profile")
    public ResponseEntity<ApiResponse<StudentFullProfileResponse>> getFullProfileByUserId(@PathVariable Long userId) {
        StudentFullProfileResponse response = studentService.getFullProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Full profile retrieved successfully", response));
    }
}