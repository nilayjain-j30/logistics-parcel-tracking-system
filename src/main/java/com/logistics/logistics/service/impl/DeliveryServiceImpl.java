package com.logistics.logistics.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.logistics.logistics.dto.ShipmentResponse;
import com.logistics.logistics.model.Shipment;
import com.logistics.logistics.model.Shipment.ShipmentStatus;
import com.logistics.logistics.repository.ShipmentRepository;
import com.logistics.logistics.service.DeliveryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final ShipmentRepository shipmentRepository;

    @Override
    public List<ShipmentResponse> getReadyForDelivery() {
        return getShipmentsByStatus(ShipmentStatus.AT_DESTINATION_HUB);
    }

    @Override
    public List<ShipmentResponse> getOutForDelivery() {
        return getShipmentsByStatus(ShipmentStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public List<ShipmentResponse> getDelivered() {
        return getShipmentsByStatus(ShipmentStatus.DELIVERED);
    }

    @Override
    public List<ShipmentResponse> getFailedDeliveries() {
        return getShipmentsByStatus(ShipmentStatus.DELIVERY_FAILED);
    }

    private List<ShipmentResponse> getShipmentsByStatus(ShipmentStatus status) {

        List<Shipment> shipments =
                shipmentRepository.findByCurrentStatus(status);

        return shipments.stream()
                .map(this::mapToResponse)
                .toList();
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
                .destinationHubName(shipment.getDestinationHub().getHubName())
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