package com.oneinternational.deviceapi.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceRequestTest {

    @Test
    void accessorsReturnProvidedValues() {
        DeviceRequest request = new DeviceRequest("Pixel 9", "Google", "AVAILABLE");

        assertEquals("Pixel 9", request.name());
        assertEquals("Google", request.brand());
        assertEquals("AVAILABLE", request.state());
    }

    @Test
    void recordEqualityComparesAllFields() {
        DeviceRequest device1 = new DeviceRequest("Pixel 9", "Google", "AVAILABLE");
        DeviceRequest device2 = new DeviceRequest("Pixel 9", "Google", "AVAILABLE");
        DeviceRequest device3 = new DeviceRequest("Pixel 9", "Google", "IN_USE");

        assertEquals(device1, device2);
        assertEquals(device1.hashCode(), device2.hashCode());
        assertEquals(false, device1.equals(device3));
    }
}
