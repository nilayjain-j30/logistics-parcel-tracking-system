package com.logistics.logistics.dto;

import java.time.LocalDateTime;

import com.logistics.logistics.model.Shipment.ServiceType;
import com.logistics.logistics.model.Shipment.PaymentMethod;
import com.logistics.logistics.model.Shipment.PaymentStatus;
import com.logistics.logistics.model.Shipment.ShipmentStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ShipmentResponse {

    private Long id;
    private String trackingNumber;

    private Long customerId;

    private String senderName;
    private String senderMobile;

    private String receiverName;
    private String receiverMobile;

    private Long originHubId;
    private String originHubName;

    private Long destinationHubId;
    private String destinationHubName;

    private Double weight;
    private ServiceType serviceType;
    private Double shippingCharge;

    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;

    private ShipmentStatus currentStatus;

    private LocalDateTime createdAt;
}