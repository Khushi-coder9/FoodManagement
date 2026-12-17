package com.foodwaste.repository;

import com.foodwaste.entity.CollectionRequest;
import com.foodwaste.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollectionRequestRepository extends JpaRepository<CollectionRequest, Long> {
    Optional<CollectionRequest> findFirstByDonation_IdAndRequestStatusOrderByRequestedAtDesc(
            Long donationId, RequestStatus requestStatus);
}
