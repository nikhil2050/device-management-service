package com.oneinternational.deviceapi.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceNotFoudnExceptionTest {

    @Test
    void messageContainsDeviceId() {
        UUID id = UUID.randomUUID();

        DeviceNotFoudnException exception = new DeviceNotFoudnException(id);

        assertEquals("Device of ID :: " + id + " not found!!", exception.getMessage());
    }
}
