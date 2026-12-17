package com.foodwaste.service;

import com.foodwaste.entity.*;
import com.foodwaste.repository.CollectionRequestRepository;
import com.foodwaste.repository.DonationRepository;
import com.foodwaste.repository.DonorRepository;
import com.foodwaste.repository.NGORepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonationServiceTest {
    @Mock
    private DonationRepository donationRepository;
    @Mock
    private DonorRepository donorRepository;
    @Mock
    private NGORepository ngoRepository;
    @Mock
    private CollectionRequestRepository collectionRequestRepository;

    private DonationService donationService;

    @BeforeEach
    void setUp() {
        donationService = new DonationService(
                donationRepository, donorRepository, ngoRepository, collectionRequestRepository);
    }

    @Test
    void acceptingThenCollectingUpdatesDonationStatus() {
        Donation donation = donation(DonationStatus.REQUESTED);
        CollectionRequest request = request(donation);
        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));
        when(collectionRequestRepository.findFirstByDonation_IdAndRequestStatusOrderByRequestedAtDesc(
                1L, RequestStatus.PENDING)).thenReturn(Optional.of(request));
        when(donationRepository.save(donation)).thenReturn(donation, donation);

        donationService.updateStatus(1L, "ACCEPTED");

        assertEquals(DonationStatus.ACCEPTED, donation.getStatus());
        assertEquals(RequestStatus.ACCEPTED, request.getRequestStatus());
        verify(collectionRequestRepository).save(request);

        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));
        donationService.updateStatus(1L, "COLLECTED");

        assertEquals(DonationStatus.COLLECTED, donation.getStatus());
    }

    @Test
    void rejectingRequestReturnsDonationToAvailable() {
        Donation donation = donation(DonationStatus.REQUESTED);
        CollectionRequest request = request(donation);
        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));
        when(collectionRequestRepository.findFirstByDonation_IdAndRequestStatusOrderByRequestedAtDesc(
                1L, RequestStatus.PENDING)).thenReturn(Optional.of(request));
        when(donationRepository.save(donation)).thenReturn(donation);

        donationService.updateStatus(1L, "REJECTED");

        assertEquals(DonationStatus.AVAILABLE, donation.getStatus());
        assertEquals(RequestStatus.REJECTED, request.getRequestStatus());
        verify(collectionRequestRepository).save(request);
    }

    private Donation donation(DonationStatus status) {
        Donation donation = new Donation();
        donation.setId(1L);
        Donor donor = new Donor();
        donor.setId(1L);
        donor.setName("Test donor");
        donation.setDonor(donor);
        donation.setStatus(status);
        donation.setExpiryTime(LocalDateTime.now().plusDays(1));
        return donation;
    }

    private CollectionRequest request(Donation donation) {
        CollectionRequest request = new CollectionRequest();
        request.setDonation(donation);
        request.setRequestStatus(RequestStatus.PENDING);
        return request;
    }
}
