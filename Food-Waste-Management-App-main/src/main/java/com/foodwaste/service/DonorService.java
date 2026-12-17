package com.foodwaste.service;

import com.foodwaste.dto.DonorRequest;
import com.foodwaste.entity.Donor;
import com.foodwaste.repository.DonorRepository;
import org.springframework.stereotype.Service;

@Service
public class DonorService {
    private final DonorRepository donorRepository;

    public DonorService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    public Donor register(DonorRequest request) {
        Donor donor = new Donor();
        donor.setName(request.name());
        donor.setOrganizationType(request.organizationType());
        donor.setPhone(request.phone());
        donor.setEmail(request.email());
        donor.setAddress(request.address());
        return donorRepository.save(donor);
    }
}
