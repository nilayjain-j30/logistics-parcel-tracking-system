package com.logistics.logistics.dto;

import com.logistics.logistics.model.Shipment.ServiceType;
import com.logistics.logistics.model.Shipment.PaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShipmentRequest {


    @NotBlank(message = "Sender name is required")
    private String senderName;

    @NotBlank(message = "Sender mobile is required")
    private String senderMobile;

    @NotBlank(message = "Receiver name is required")
    private String receiverName;

    @NotBlank(message = "Receiver mobile is required")
    private String receiverMobile;

    @NotNull(message = "Origin hub ID is required")
    private Long originHubId;

    @NotNull(message = "Destination hub ID is required")
    private Long destinationHubId;

    @NotNull(message = "Parcel weight is required")
    @DecimalMin(value = "0.1", message = "Weight must be greater than zero")
    private Double weight;

    @NotNull(message = "Service type is required")
    private ServiceType serviceType;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

}