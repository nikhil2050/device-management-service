package com.oneinternational.deviceapi.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleDeviceNotFoundExceptionReturnsNotFoundProblemDetail() {
        UUID id = UUID.randomUUID();
        DeviceNotFoudnException exception = new DeviceNotFoudnException(id);

        ProblemDetail result = handler.handleDeviceNotFoundException(exception);

        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatus());
        assertEquals("Device not found", result.getTitle());
        assertEquals(exception.getMessage(), result.getDetail());
    }
}
