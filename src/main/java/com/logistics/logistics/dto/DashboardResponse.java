package com.logistics.logistics.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DashboardResponse {

    private long totalShipments;

    private long bookedShipments;

    private long inTransitShipments;

    private long deliveredShipments;

    private long failedDeliveries;

    private long totalCustomers;

    private long totalHubs;

    private long activeHubs;

    private long shipmentsBookedToday;
}