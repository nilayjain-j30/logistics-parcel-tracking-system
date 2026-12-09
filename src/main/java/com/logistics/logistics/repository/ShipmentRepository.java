package com.logistics.logistics.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.logistics.logistics.model.Shipment;
import com.logistics.logistics.model.Shipment.ShipmentStatus;

@Repository
public interface ShipmentRepository
        extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    boolean existsByTrackingNumber(String trackingNumber);

    List<Shipment> findByCurrentStatus(ShipmentStatus currentStatus);
    List<Shipment> findByCustomerId(Long customerId);

    Optional<Shipment> findByIdAndCustomerId(Long id, Long customerId);

    long countByCurrentStatus(Shipment.ShipmentStatus status);

    long countByCreatedAtGreaterThanEqual(
            java.time.LocalDateTime startOfDay
    );
}