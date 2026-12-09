package com.logistics.logistics.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistics.logistics.dto.ShipmentStatusUpdateRequest;
import com.logistics.logistics.dto.ShipmentTrackingResponse;
import com.logistics.logistics.dto.TrackingEventResponse;
import com.logistics.logistics.exception.ResourceNotFoundException;
import com.logistics.logistics.model.Shipment;
import com.logistics.logistics.model.TrackingEvent;
import com.logistics.logistics.model.User;
import com.logistics.logistics.repository.ShipmentRepository;
import com.logistics.logistics.repository.TrackingEventRepository;
import com.logistics.logistics.repository.UserRepository;
import com.logistics.logistics.service.ShipmentTrackingService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShipmentTrackingServiceImpl
        implements ShipmentTrackingService {

    private final ShipmentRepository shipmentRepository;
    private final TrackingEventRepository trackingEventRepository;
    private final UserRepository userRepository;

    private static final Map<Shipment.ShipmentStatus,
            Set<Shipment.ShipmentStatus>> ALLOWED_TRANSITIONS = Map.of(
            Shipment.ShipmentStatus.BOOKED,
            Set.of(Shipment.ShipmentStatus.PICKED_UP),

            Shipment.ShipmentStatus.PICKED_UP,
            Set.of(Shipment.ShipmentStatus.IN_TRANSIT),

            Shipment.ShipmentStatus.IN_TRANSIT,
            Set.of(Shipment.ShipmentStatus.AT_DESTINATION_HUB),

            Shipment.ShipmentStatus.AT_DESTINATION_HUB,
            Set.of(Shipment.ShipmentStatus.OUT_FOR_DELIVERY),

            Shipment.ShipmentStatus.OUT_FOR_DELIVERY,
            Set.of(
                    Shipment.ShipmentStatus.DELIVERED,
                    Shipment.ShipmentStatus.DELIVERY_FAILED
            ),

            Shipment.ShipmentStatus.DELIVERY_FAILED,
            Set.of(Shipment.ShipmentStatus.OUT_FOR_DELIVERY)
    );

    @Override
    @Transactional(readOnly = true)
    public ShipmentTrackingResponse trackShipment(String trackingNumber) {

        Shipment shipment = findShipment(trackingNumber);

        List<TrackingEventResponse> history =
                trackingEventRepository
                        .findByShipmentIdOrderByCreatedAtAsc(shipment.getId())
                        .stream()
                        .map(this::mapToEventResponse)
                        .toList();

        return ShipmentTrackingResponse.builder()
                .trackingNumber(shipment.getTrackingNumber())
                .senderName(shipment.getSenderName())
                .receiverName(shipment.getReceiverName())
                .originHub(shipment.getOriginHub().getHubName())
                .destinationHub(
                        shipment.getDestinationHub().getHubName()
                )
                .currentStatus(
                        shipment.getCurrentStatus().name()
                )
                .trackingHistory(history)
                .build();
    }

    @Override
    @Transactional
    public ShipmentTrackingResponse updateShipmentStatus(
            String trackingNumber,
            ShipmentStatusUpdateRequest request) {

        Shipment shipment = findShipment(trackingNumber);

        User updatedBy = getLoggedInUser();

        if (updatedBy.getRole() != User.Role.ADMIN &&
                updatedBy.getRole() != User.Role.STAFF) {

            throw new IllegalArgumentException(
                    "Only ADMIN or STAFF can update shipment status");
        }

        if (!updatedBy.isActive()
                || (updatedBy.getRole() != User.Role.ADMIN
                && updatedBy.getRole() != User.Role.STAFF)) {

            throw new IllegalArgumentException(
                    "Only active staff or administrators can update shipment status"
            );
        }

        Shipment.ShipmentStatus currentStatus =
                shipment.getCurrentStatus();

        Shipment.ShipmentStatus newStatus = request.getStatus();

        Set<Shipment.ShipmentStatus> allowedStatuses =
                ALLOWED_TRANSITIONS.getOrDefault(
                        currentStatus,
                        Set.of()
                );

        if (!allowedStatuses.contains(newStatus)) {
            throw new IllegalArgumentException(
                    "Cannot change shipment status from "
                            + currentStatus + " to " + newStatus
            );
        }

        shipment.setCurrentStatus(newStatus);

        shipmentRepository.save(shipment);

        TrackingEvent event = TrackingEvent.builder()
                .shipment(shipment)
                .status(newStatus)
                .location(request.getLocation())
                .description(request.getDescription())
                .updatedBy(updatedBy)
                .build();

        trackingEventRepository.save(event);

        return trackShipment(trackingNumber);
    }

    private Shipment findShipment(String trackingNumber) {

        return shipmentRepository
                .findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with tracking number: "
                                + trackingNumber
                ));
    }

    private TrackingEventResponse mapToEventResponse(
            TrackingEvent event) {

        return TrackingEventResponse.builder()
                .id(event.getId())
                .status(event.getStatus())
                .location(event.getLocation())
                .description(event.getDescription())
                .updatedByName(event.getUpdatedBy().getName())
                .createdAt(event.getCreatedAt())
                .build();
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("User is not authenticated");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }
}