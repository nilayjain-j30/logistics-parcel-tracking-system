package com.logistics.logistics.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.logistics.logistics.dto.ShipmentResponse;
import com.logistics.logistics.service.DeliveryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping("/ready")
    public List<ShipmentResponse> getReadyForDelivery() {
        return deliveryService.getReadyForDelivery();
    }

    @GetMapping("/out-for-delivery")
    public List<ShipmentResponse> getOutForDelivery() {
        return deliveryService.getOutForDelivery();
    }

    @GetMapping("/delivered")
    public List<ShipmentResponse> getDelivered() {
        return deliveryService.getDelivered();
    }

    @GetMapping("/failed")
    public List<ShipmentResponse> getFailedDeliveries() {
        return deliveryService.getFailedDeliveries();
    }
}