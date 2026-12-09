package com.logistics.logistics.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.logistics.logistics.dto.DashboardResponse;
import com.logistics.logistics.model.Shipment.ShipmentStatus;
import com.logistics.logistics.model.User.Role;
import com.logistics.logistics.repository.HubRepository;
import com.logistics.logistics.repository.ShipmentRepository;
import com.logistics.logistics.repository.UserRepository;
import com.logistics.logistics.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ShipmentRepository shipmentRepository;
    private final UserRepository userRepository;
    private final HubRepository hubRepository;

    @Override
    public DashboardResponse getDashboardStatistics() {

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        long totalShipments = shipmentRepository.count();

        long bookedShipments =
                shipmentRepository.countByCurrentStatus(ShipmentStatus.BOOKED);

        long inTransitShipments =
                shipmentRepository.countByCurrentStatus(ShipmentStatus.IN_TRANSIT);

        long deliveredShipments =
                shipmentRepository.countByCurrentStatus(ShipmentStatus.DELIVERED);

        long failedDeliveries =
                shipmentRepository.countByCurrentStatus(ShipmentStatus.DELIVERY_FAILED);

        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);

        long totalHubs = hubRepository.count();

        long activeHubs = hubRepository.countByActiveTrue();

        long shipmentsBookedToday =
                shipmentRepository.countByCreatedAtGreaterThanEqual(startOfDay);

        return DashboardResponse.builder()
                .totalShipments(totalShipments)
                .bookedShipments(bookedShipments)
                .inTransitShipments(inTransitShipments)
                .deliveredShipments(deliveredShipments)
                .failedDeliveries(failedDeliveries)
                .totalCustomers(totalCustomers)
                .totalHubs(totalHubs)
                .activeHubs(activeHubs)
                .shipmentsBookedToday(shipmentsBookedToday)
                .build();
    }
}