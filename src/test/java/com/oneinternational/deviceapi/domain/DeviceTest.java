package com.oneinternational.deviceapi.domain;

import com.oneinternational.deviceapi.exception.DeviceInUseException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void changeNameUpdatesNameWhenDeviceIsNotInUse() {
        Device device = new Device("Pixel 9", "Google", DeviceState.AVAILABLE);

        device.changeName("Pixel 10", DeviceState.AVAILABLE, DeviceState.AVAILABLE);

        assertEquals("Pixel 10", device.getName());
    }

    @Test
    void changeNameRejectsNullAndBlankNames() {
        Device device = new Device("Pixel 9", "Google", DeviceState.AVAILABLE);

        assertThrows(IllegalArgumentException.class,
                () -> device.changeName(null, DeviceState.AVAILABLE, DeviceState.AVAILABLE));
        assertThrows(IllegalArgumentException.class,
                () -> device.changeName("   ", DeviceState.AVAILABLE, DeviceState.AVAILABLE));
        assertEquals("Pixel 9", device.getName());
    }

    @Test
    void changeNameRejectsDeviceInUse() {
        Device device = new Device("Pixel 9", "Google", DeviceState.IN_USE);

        DeviceInUseException exception = assertThrows(DeviceInUseException.class,
                () -> device.changeName("Pixel 10", DeviceState.IN_USE, DeviceState.IN_USE));

        assertEquals("Cannot change the name of a device that is currently IN_USE.", exception.getMessage());
        assertEquals("Pixel 9", device.getName());
    }

    @Test
    void changeBrandUpdatesBrand() {
        Device device = new Device("Galaxy S24", "Samsung", DeviceState.AVAILABLE);

        device.changeBrand("Google", DeviceState.AVAILABLE, DeviceState.AVAILABLE);

        assertEquals("Google", device.getBrand());
    }

    @Test
    void changeBrandRejectsNullAndBlankBrands() {
        Device device = new Device("Galaxy S24", "Samsung", DeviceState.AVAILABLE);

        assertThrows(IllegalArgumentException.class,
                () -> device.changeBrand(null, DeviceState.AVAILABLE, DeviceState.AVAILABLE));
        assertThrows(IllegalArgumentException.class,
                () -> device.changeBrand(" ", DeviceState.AVAILABLE, DeviceState.AVAILABLE));
        assertEquals("Samsung", device.getBrand());
    }

    @Test
    void changeBrandRejectsNewStateInUse() {
        Device device = new Device("Galaxy S24", "Samsung", DeviceState.AVAILABLE);

        DeviceInUseException exception = assertThrows(DeviceInUseException.class,
                () -> device.changeBrand("Google", DeviceState.AVAILABLE, DeviceState.IN_USE));

        assertEquals("Cannot change the name of a device that is currently IN_USE.", exception.getMessage());
        assertEquals("Samsung", device.getBrand());
    }

    @Test
    void setStateUpdatesState() {
        Device device = new Device("Pixel 9", "Google", DeviceState.AVAILABLE);

        device.setState(DeviceState.IN_USE);

        assertEquals(DeviceState.IN_USE, device.getState());
    }
}
