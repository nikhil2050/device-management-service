package com.oneinternational.deviceapi.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceInUseExceptionTest {

    @Test
    void messageIsStored() {
        DeviceInUseException exception = new DeviceInUseException("Device is in use");

        assertEquals("Device is in use", exception.getMessage());
    }
}
