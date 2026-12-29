package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.entity.Batch;
import com.smartplacement.smartplacement.entity.College;
import com.smartplacement.smartplacement.entity.Department;
import com.smartplacement.smartplacement.service.MasterDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/master")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MasterDataController {

    private final MasterDataService masterDataService;

    // --- Colleges ---
    @GetMapping("/colleges")
    public ResponseEntity<ApiResponse<List<College>>> getColleges() {
        return ResponseEntity.ok(ApiResponse.success("Colleges retrieved", masterDataService.getAllColleges()));
    }

    @PostMapping("/colleges")
    @PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
    public ResponseEntity<ApiResponse<College>> addCollege(@RequestBody Map<String, String> body) {
        College saved = masterDataService.addCollege(body.get("name"), body.get("code"));
        return new ResponseEntity<>(ApiResponse.success("College added", saved), HttpStatus.CREATED);
    }

    @DeleteMapping("/colleges/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCollege(@PathVariable Long id) {
        masterDataService.deleteCollege(id);
        return ResponseEntity.ok(ApiResponse.success("College deleted"));
    }

    // --- Departments ---
    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<Department>>> getDepartments() {
        return ResponseEntity.ok(ApiResponse.success("Departments retrieved", masterDataService.getAllDepartments()));
    }

    @PostMapping("/departments")
    @PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
    public ResponseEntity<ApiResponse<Department>> addDepartment(@RequestBody Map<String, String> body) {
        Department saved = masterDataService.addDepartment(body.get("name"));
        return new ResponseEntity<>(ApiResponse.success("Department added", saved), HttpStatus.CREATED);
    }

    @DeleteMapping("/departments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        masterDataService.deleteDepartment(id);
        return ResponseEntity.ok(ApiResponse.success("Department deleted"));
    }

    // --- Batches ---
    @GetMapping("/batches")
    public ResponseEntity<ApiResponse<List<Batch>>> getBatches() {
        return ResponseEntity.ok(ApiResponse.success("Batches retrieved", masterDataService.getAllBatches()));
    }

    @PostMapping("/batches")
    @PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
    public ResponseEntity<ApiResponse<Batch>> addBatch(@RequestBody Map<String, Integer> body) {
        Batch saved = masterDataService.addBatch(body.get("graduationYear"));
        return new ResponseEntity<>(ApiResponse.success("Batch added", saved), HttpStatus.CREATED);
    }

    @DeleteMapping("/batches/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TPO_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteBatch(@PathVariable Long id) {
        masterDataService.deleteBatch(id);
        return ResponseEntity.ok(ApiResponse.success("Batch deleted"));
    }
}
