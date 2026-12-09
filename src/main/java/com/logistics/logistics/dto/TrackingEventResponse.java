package com.logistics.logistics.dto;

import java.time.LocalDateTime;

import com.logistics.logistics.model.Shipment.ShipmentStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TrackingEventResponse {

    private Long id;

    private ShipmentStatus status;

    private String location;

    private String description;

    private String updatedByName;

    private LocalDateTime createdAt;
}