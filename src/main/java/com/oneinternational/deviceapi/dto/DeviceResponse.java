package com.oneinternational.deviceapi.dto;

import com.oneinternational.deviceapi.domain.Device;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO class for Device Response.
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
public record DeviceResponse(UUID id, String name, String brand, String state, Instant creationTime) {

    public static DeviceResponse fromDeviceEntity(Device device) {
        return new DeviceResponse(
                device.getId(), device.getName(), device.getBrand(), device.getState().name(), device.getCreationTime());
    }
}
