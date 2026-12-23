package com.oneinternational.deviceapi.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceTest {

    @Test
    void constructorSetsFieldsAndCreationTime() {
        Instant before = Instant.now();
        Device device = new Device("Pixel 9", "Google", DeviceState.AVAILABLE);
        Instant after = Instant.now();

        assertEquals("Pixel 9", device.getName());
        assertEquals("Google", device.getBrand());
        assertEquals(DeviceState.AVAILABLE, device.getState());
        assertNotNull(device.getCreationTime());
        assertTrue(!device.getCreationTime().isBefore(before) && !device.getCreationTime().isAfter(after),
                "creationTime should be set between before and after instants");
        assertNull(device.getId());
    }

    @Test
    void gettersReturnConstructorValues() {
        Device device = new Device("Galaxy S24", "Samsung", DeviceState.IN_USE);

        assertEquals("Galaxy S24", device.getName());
        assertEquals("Samsung", device.getBrand());
        assertEquals(DeviceState.IN_USE, device.getState());
    }

    @Test
    void protectedNoArgConstructorIsAvailableForJpa() {
        Device device = new Device();

        assertNull(device.getId());
        assertNull(device.getName());
        assertNull(device.getBrand());
        assertNull(device.getState());
        assertNull(device.getCreationTime());
    }
}
