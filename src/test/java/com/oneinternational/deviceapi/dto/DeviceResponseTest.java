package com.oneinternational.deviceapi.dto;

import com.oneinternational.deviceapi.domain.Device;
import com.oneinternational.deviceapi.domain.DeviceState;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeviceResponseTest {

    @Test
    void fromDeviceEntityMapsAllFields() {
        Device device = new Device("Pixel 9", "Google", DeviceState.AVAILABLE);
        UUID id = UUID.randomUUID();
        ReflectionTestUtils.setField(device, "id", id);

        DeviceResponse response = DeviceResponse.fromDeviceEntity(device);

        assertEquals(id, response.id());
        assertEquals("Pixel 9", response.name());
        assertEquals("Google", response.brand());
        assertEquals("AVAILABLE", response.state());
        assertEquals(device.getCreationTime(), response.creationTime());
    }

    @Test
    void fromDeviceEntityMapsEnumUsingItsName() {
        Device device = new Device("Galaxy S24", "Samsung", DeviceState.INACTIVE);

        DeviceResponse response = DeviceResponse.fromDeviceEntity(device);

        assertEquals("Galaxy S24", response.name());
        assertEquals("Samsung", response.brand());
        assertEquals("INACTIVE", response.state());
    }

    @Test
    void fromDeviceEntityWithNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DeviceResponse.fromDeviceEntity(null));
    }
}
