package com.logistics.logistics.service;

import com.logistics.logistics.dto.ShipmentStatusUpdateRequest;
import com.logistics.logistics.dto.ShipmentTrackingResponse;

public interface ShipmentTrackingService {

    ShipmentTrackingResponse trackShipment(String trackingNumber);

    ShipmentTrackingResponse updateShipmentStatus(
            String trackingNumber,
            ShipmentStatusUpdateRequest request
    );
}