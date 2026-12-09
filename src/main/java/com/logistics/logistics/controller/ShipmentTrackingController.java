package com.logistics.logistics.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.logistics.logistics.dto.ShipmentStatusUpdateRequest;
import com.logistics.logistics.dto.ShipmentTrackingResponse;
import com.logistics.logistics.service.ShipmentTrackingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class ShipmentTrackingController {

    private final ShipmentTrackingService trackingService;

    // Track shipment using tracking number
    @GetMapping("/{trackingNumber}")
    public ResponseEntity<ShipmentTrackingResponse> trackShipment(
            @PathVariable String trackingNumber) {

        return ResponseEntity.ok(
                trackingService.trackShipment(trackingNumber)
        );
    }

    // Update shipment status
    @PatchMapping("/{trackingNumber}/status")
    public ResponseEntity<ShipmentTrackingResponse> updateStatus(
            @PathVariable String trackingNumber,
            @Valid @RequestBody ShipmentStatusUpdateRequest request) {

        return ResponseEntity.ok(
                trackingService.updateShipmentStatus(
                        trackingNumber, request
                )
        );
    }
}