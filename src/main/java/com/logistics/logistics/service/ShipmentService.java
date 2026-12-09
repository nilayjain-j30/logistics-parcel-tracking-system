package com.logistics.logistics.service;

import java.util.List;

import com.logistics.logistics.dto.ShipmentRequest;
import com.logistics.logistics.dto.ShipmentResponse;

public interface ShipmentService {

    ShipmentResponse bookShipment(ShipmentRequest request);

    List<ShipmentResponse> getAllShipments();

    ShipmentResponse getShipmentById(Long id);

    List<ShipmentResponse> getMyShipments();

    ShipmentResponse getMyShipmentById(Long id);
}