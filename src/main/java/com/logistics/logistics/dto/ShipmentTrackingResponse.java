package com.logistics.logistics.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ShipmentTrackingResponse {

    private String trackingNumber;

    private String senderName;

    private String receiverName;

    private String originHub;

    private String destinationHub;

    private String currentStatus;

    private List<TrackingEventResponse> trackingHistory;
}