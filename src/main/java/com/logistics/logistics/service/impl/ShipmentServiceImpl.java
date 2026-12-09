package com.logistics.logistics.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistics.logistics.dto.ShipmentRequest;
import com.logistics.logistics.dto.ShipmentResponse;
import com.logistics.logistics.exception.ResourceNotFoundException;
import com.logistics.logistics.model.Hub;
import com.logistics.logistics.model.Shipment;
import com.logistics.logistics.model.User;
import com.logistics.logistics.repository.HubRepository;
import com.logistics.logistics.repository.ShipmentRepository;
import com.logistics.logistics.repository.UserRepository;
import com.logistics.logistics.service.ShipmentService;
import com.logistics.logistics.model.TrackingEvent;
import com.logistics.logistics.repository.TrackingEventRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.logistics.logistics.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final HubRepository hubRepository;
    private final TrackingEventRepository trackingEventRepository;


    @Override
    @Transactional
    public ShipmentResponse bookShipment(ShipmentRequest request) {

        // Validate customer
        User customer = getLoggedInUser();

        if (!customer.isActive()
                || customer.getRole() != User.Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Only active customers can book shipments"
            );
        }

        // Validate origin hub
        Hub originHub = hubRepository.findById(request.getOriginHubId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Origin hub not found"
                ));

        if (!originHub.isActive()) {
            throw new IllegalArgumentException(
                    "Origin hub is inactive"
            );
        }

        // Validate destination hub
        Hub destinationHub = hubRepository
                .findById(request.getDestinationHubId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destination hub not found"
                ));

        if (!destinationHub.isActive()) {
            throw new IllegalArgumentException(
                    "Destination hub is inactive"
            );
        }

        if (originHub.getId().equals(destinationHub.getId())) {
            throw new IllegalArgumentException(
                    "Origin and destination hubs must be different"
            );
        }

        // Calculate shipping charge
        double shippingCharge = calculateShippingCharge(
                request.getWeight(),
                request.getServiceType()
        );

        // Generate tracking number
        String trackingNumber = generateTrackingNumber();

        // Create shipment
        Shipment shipment = Shipment.builder()
                .trackingNumber(trackingNumber)
                .customer(customer)
                .senderName(request.getSenderName())
                .senderMobile(request.getSenderMobile())
                .receiverName(request.getReceiverName())
                .receiverMobile(request.getReceiverMobile())
                .originHub(originHub)
                .destinationHub(destinationHub)
                .weight(request.getWeight())
                .serviceType(request.getServiceType())
                .shippingCharge(shippingCharge)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(Shipment.PaymentStatus.PENDING)
                .currentStatus(Shipment.ShipmentStatus.BOOKED)
                .build();

        Shipment savedShipment = shipmentRepository.save(shipment);

        TrackingEvent initialEvent = TrackingEvent.builder()
                .shipment(savedShipment)
                .status(Shipment.ShipmentStatus.BOOKED)
                .location(originHub.getCity())
                .description("Shipment booked successfully")
                .updatedBy(customer)
                .build();

        trackingEventRepository.save(initialEvent);
        return mapToResponse(savedShipment);
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    @Override
    public List<ShipmentResponse> getMyShipments() {

        User user = getLoggedInUser();

        return shipmentRepository.findByCustomerId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ShipmentResponse getMyShipmentById(Long id) {

        User user = getLoggedInUser();

        Shipment shipment = shipmentRepository
                .findByIdAndCustomerId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shipment not found"));

        return mapToResponse(shipment);
    }

    @Override
    public List<ShipmentResponse> getAllShipments() {

        return shipmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ShipmentResponse getShipmentById(Long id) {

        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with ID: " + id
                ));

        return mapToResponse(shipment);
    }

    private double calculateShippingCharge(
            Double weight,
            Shipment.ServiceType serviceType) {

        double baseCharge;
        double perKgCharge;

        if (serviceType == Shipment.ServiceType.STANDARD) {
            baseCharge = 50;
            perKgCharge = 20;
        } else {
            baseCharge = 100;
            perKgCharge = 35;
        }

        return baseCharge + (weight * perKgCharge);
    }

    private String generateTrackingNumber() {

        String trackingNumber;

        do {
            trackingNumber = "LGS" +
                    UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 10)
                            .toUpperCase();

        } while (shipmentRepository.existsByTrackingNumber(trackingNumber));

        return trackingNumber;
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {

        return ShipmentResponse.builder()
                .id(shipment.getId())
                .trackingNumber(shipment.getTrackingNumber())
                .customerId(shipment.getCustomer().getId())
                .senderName(shipment.getSenderName())
                .senderMobile(shipment.getSenderMobile())
                .receiverName(shipment.getReceiverName())
                .receiverMobile(shipment.getReceiverMobile())
                .originHubId(shipment.getOriginHub().getId())
                .originHubName(shipment.getOriginHub().getHubName())
                .destinationHubId(shipment.getDestinationHub().getId())
                .destinationHubName(
                        shipment.getDestinationHub().getHubName()
                )
                .weight(shipment.getWeight())
                .serviceType(shipment.getServiceType())
                .shippingCharge(shipment.getShippingCharge())
                .paymentMethod(shipment.getPaymentMethod())
                .paymentStatus(shipment.getPaymentStatus())
                .currentStatus(shipment.getCurrentStatus())
                .createdAt(shipment.getCreatedAt())
                .build();
    }
}