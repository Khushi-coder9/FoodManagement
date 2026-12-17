package com.foodwaste.service;

import com.foodwaste.dto.*;
import com.foodwaste.entity.*;
import com.foodwaste.exception.ConflictException;
import com.foodwaste.exception.InvalidRequestException;
import com.foodwaste.exception.NotFoundException;
import com.foodwaste.repository.CollectionRequestRepository;
import com.foodwaste.repository.DonationRepository;
import com.foodwaste.repository.DonorRepository;
import com.foodwaste.repository.NGORepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class DonationService {
    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final NGORepository ngoRepository;
    private final CollectionRequestRepository collectionRequestRepository;

    public DonationService(
            DonationRepository donationRepository,
            DonorRepository donorRepository,
            NGORepository ngoRepository,
            CollectionRequestRepository collectionRequestRepository) {
        this.donationRepository = donationRepository;
        this.donorRepository = donorRepository;
        this.ngoRepository = ngoRepository;
        this.collectionRequestRepository = collectionRequestRepository;
    }

    @Transactional
    public DonationResponse postDonation(DonationRequest request) {
        Donor donor = donorRepository.findById(request.donorId())
                .orElseThrow(() -> new NotFoundException("Donor " + request.donorId() + " was not found"));

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setFoodName(request.foodName());
        donation.setFoodType(request.foodType());
        donation.setQuantityKg(request.quantityKg());
        donation.setPickupLocation(request.pickupLocation());
        donation.setExpiryTime(request.expiryTime());
        donation.setStatus(DonationStatus.AVAILABLE);
        return DonationResponse.from(donationRepository.save(donation));
    }

    @Transactional(readOnly = true)
    public List<DonationResponse> findAvailableDonations() {
        return donationRepository
                .findByStatusAndExpiryTimeAfterOrderByCreatedAtDesc(DonationStatus.AVAILABLE, LocalDateTime.now())
                .stream()
                .map(DonationResponse::from)
                .toList();
    }

    @Transactional
    public CollectionRequestResponse requestCollection(Long donationId, Long ngoId) {
        Donation donation = findDonation(donationId);
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new ConflictException("Only available donations can be requested");
        }
        if (!donation.getExpiryTime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("This donation has expired");
        }

        NGO ngo = ngoRepository.findById(ngoId)
                .orElseThrow(() -> new NotFoundException("NGO " + ngoId + " was not found"));

        CollectionRequest collectionRequest = new CollectionRequest();
        collectionRequest.setDonation(donation);
        collectionRequest.setNgo(ngo);
        collectionRequest.setRequestStatus(RequestStatus.PENDING);
        donation.setStatus(DonationStatus.REQUESTED);
        donationRepository.save(donation);

        return CollectionRequestResponse.from(collectionRequestRepository.save(collectionRequest));
    }

    @Transactional
    public DonationResponse updateStatus(Long donationId, String requestedStatus) {
        Donation donation = findDonation(donationId);
        String normalizedStatus = requestedStatus.trim().toUpperCase(Locale.ROOT);

        if ("REJECTED".equals(normalizedStatus)) {
            rejectCollectionRequest(donation);
        } else {
            DonationStatus nextStatus;
            try {
                nextStatus = DonationStatus.valueOf(normalizedStatus);
            } catch (IllegalArgumentException exception) {
                throw new InvalidRequestException(
                        "Status must be AVAILABLE, REQUESTED, ACCEPTED, COLLECTED, or REJECTED");
            }
            updateCollectionWorkflow(donation, nextStatus);
        }

        return DonationResponse.from(donationRepository.save(donation));
    }

    @Transactional(readOnly = true)
    public DonationStatistics getStatistics() {
        return new DonationStatistics(
                donationRepository.count(),
                donationRepository.sumAllQuantities(),
                donationRepository.countByStatus(DonationStatus.COLLECTED),
                donationRepository.sumQuantitiesByStatus(DonationStatus.COLLECTED)
        );
    }

    private Donation findDonation(Long donationId) {
        return donationRepository.findById(donationId)
                .orElseThrow(() -> new NotFoundException("Donation " + donationId + " was not found"));
    }

    private void rejectCollectionRequest(Donation donation) {
        if (donation.getStatus() != DonationStatus.REQUESTED) {
            throw new ConflictException("Only a donation with a pending request can be rejected");
        }
        CollectionRequest request = findRequest(donation, RequestStatus.PENDING);
        request.setRequestStatus(RequestStatus.REJECTED);
        collectionRequestRepository.save(request);
        donation.setStatus(DonationStatus.AVAILABLE);
    }

    private void updateCollectionWorkflow(Donation donation, DonationStatus nextStatus) {
        if (nextStatus == DonationStatus.ACCEPTED) {
            if (donation.getStatus() != DonationStatus.REQUESTED) {
                throw new ConflictException("Only a requested donation can be accepted");
            }
            CollectionRequest request = findRequest(donation, RequestStatus.PENDING);
            request.setRequestStatus(RequestStatus.ACCEPTED);
            collectionRequestRepository.save(request);
            donation.setStatus(nextStatus);
            return;
        }

        if (nextStatus == DonationStatus.COLLECTED) {
            if (donation.getStatus() != DonationStatus.ACCEPTED) {
                throw new ConflictException("Only an accepted donation can be marked collected");
            }
            donation.setStatus(nextStatus);
            return;
        }

        throw new ConflictException("Donation status can only move to ACCEPTED, COLLECTED, or REJECTED");
    }

    private CollectionRequest findRequest(Donation donation, RequestStatus status) {
        return collectionRequestRepository
                .findFirstByDonation_IdAndRequestStatusOrderByRequestedAtDesc(donation.getId(), status)
                .orElseThrow(() -> new ConflictException("No " + status.name().toLowerCase() + " request exists"));
    }
}
