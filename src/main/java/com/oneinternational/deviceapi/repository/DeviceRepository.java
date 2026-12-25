package com.oneinternational.deviceapi.repository;

import com.oneinternational.deviceapi.domain.Device;
import com.oneinternational.deviceapi.domain.DeviceState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Devices
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    // Can make it Pageable if required in future
    List<Device> findByBrand(String brand);

    // Can make it Pageable if required in future
    List<Device> findByState(DeviceState stats);

    // Futurescope
//    Device findByBrandAndState(String brand, DeviceState state);
}
