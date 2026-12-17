package com.foodwaste.controller;

import com.foodwaste.dto.DonorRequest;
import com.foodwaste.entity.Donor;
import com.foodwaste.service.DonorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donors")
public class DonorController {
    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Donor register(@Valid @RequestBody DonorRequest request) {
        return donorService.register(request);
    }
}
