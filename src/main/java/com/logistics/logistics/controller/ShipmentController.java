package com.logistics.logistics.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.logistics.logistics.dto.ShipmentRequest;
import com.logistics.logistics.dto.ShipmentResponse;
import com.logistics.logistics.service.ShipmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    // Book shipment
    @PostMapping
    public ResponseEntity<ShipmentResponse> bookShipment(
            @Valid @RequestBody ShipmentRequest request) {

        ShipmentResponse response =
                shipmentService.bookShipment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all shipments
    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> getAllShipments() {

        return ResponseEntity.ok(
                shipmentService.getAllShipments()
        );
    }

    // Get shipment by ID
    @GetMapping("/{id}")
    public ResponseEntity<ShipmentResponse> getShipmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                shipmentService.getShipmentById(id)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<ShipmentResponse>> getMyShipments() {

        return ResponseEntity.ok(
                shipmentService.getMyShipments()
        );
    }

    @GetMapping("/my/{id}")
    public ResponseEntity<ShipmentResponse> getMyShipmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                shipmentService.getMyShipmentById(id)
        );
    }

}