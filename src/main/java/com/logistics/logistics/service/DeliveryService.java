package com.logistics.logistics.service;

import java.util.List;

import com.logistics.logistics.dto.ShipmentResponse;

public interface DeliveryService {

    List<ShipmentResponse> getReadyForDelivery();

    List<ShipmentResponse> getOutForDelivery();

    List<ShipmentResponse> getDelivered();

    List<ShipmentResponse> getFailedDeliveries();
}