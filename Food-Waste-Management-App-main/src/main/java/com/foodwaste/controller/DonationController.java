package com.foodwaste.controller;

import com.foodwaste.dto.*;
import com.foodwaste.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {
    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonationResponse postDonation(@Valid @RequestBody DonationRequest request) {
        return donationService.postDonation(request);
    }

    @GetMapping("/available")
    public List<DonationResponse> getAvailableDonations() {
        return donationService.findAvailableDonations();
    }

    @PostMapping("/{id}/request")
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionRequestResponse requestCollection(
            @PathVariable Long id,
            @Valid @RequestBody CollectionRequestCreate request) {
        return donationService.requestCollection(id, request.ngoId());
    }

    @PutMapping("/{id}/status")
    public DonationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return donationService.updateStatus(id, request.status());
    }

    @GetMapping("/statistics")
    public DonationStatistics getStatistics() {
        return donationService.getStatistics();
    }
}
