package com.logistics.logistics.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "shipments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String trackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(nullable = false)
    private String senderName;

    @Column(nullable = false)
    private String senderMobile;

    @Column(nullable = false)
    private String receiverName;

    @Column(nullable = false)
    private String receiverMobile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_hub_id", nullable = false)
    private Hub originHub;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_hub_id", nullable = false)
    private Hub destinationHub;

    @Column(nullable = false)
    private Double weight;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType serviceType;

    @Column(nullable = false)
    private Double shippingCharge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus currentStatus;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum ServiceType {
        STANDARD, EXPRESS
    }

    public enum PaymentMethod {
        PREPAID, CASH_ON_DELIVERY
    }

    public enum PaymentStatus {
        PENDING, PAID
    }

    public enum ShipmentStatus {
        BOOKED,
        PICKED_UP,
        IN_TRANSIT,
        AT_DESTINATION_HUB,
        OUT_FOR_DELIVERY,
        DELIVERED,
        DELIVERY_FAILED
    }
}