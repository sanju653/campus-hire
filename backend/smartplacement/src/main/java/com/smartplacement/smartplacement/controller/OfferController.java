package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.OfferRequest;
import com.smartplacement.smartplacement.dto.OfferResponse;
import com.smartplacement.smartplacement.service.OfferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/offers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OfferController {

    private final OfferService offerService;

    // 1. Recruiter creates an Offer
    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<OfferResponse>> createOffer(@Valid @RequestBody OfferRequest request) {
        OfferResponse response = offerService.createOffer(request);
        return new ResponseEntity<>(
                ApiResponse.success("Offer extended successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Student accepts an Offer
    @PatchMapping("/{offerId}/accept")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<OfferResponse>> acceptOffer(@PathVariable Long offerId) {
        OfferResponse response = offerService.acceptOffer(offerId);
        return ResponseEntity.ok(ApiResponse.success("Congratulations! Offer accepted and placement recorded.", response));
    }

    // 3. Student declines an Offer
    @PatchMapping("/{offerId}/decline")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<OfferResponse>> declineOffer(@PathVariable Long offerId) {
        OfferResponse response = offerService.declineOffer(offerId);
        return ResponseEntity.ok(ApiResponse.success("Offer declined", response));
    }

    // 4. View offers of a Student (Student Dashboard)
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<OfferResponse>>> getOffersByStudent(@PathVariable Long studentId) {
        List<OfferResponse> offers = offerService.getOffersByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Offers retrieved successfully", offers));
    }
}