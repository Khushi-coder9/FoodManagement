package com.foodwaste.dto;

import com.foodwaste.entity.CollectionRequest;
import com.foodwaste.entity.RequestStatus;
import java.time.LocalDateTime;

public record CollectionRequestResponse(
        Long id,
        Long donationId,
        Long ngoId,
        String ngoName,
        RequestStatus requestStatus,
        LocalDateTime requestedAt
) {
    public static CollectionRequestResponse from(CollectionRequest request) {
        return new CollectionRequestResponse(
                request.getId(),
                request.getDonation().getId(),
                request.getNgo().getId(),
                request.getNgo().getName(),
                request.getRequestStatus(),
                request.getRequestedAt()
        );
    }
}
