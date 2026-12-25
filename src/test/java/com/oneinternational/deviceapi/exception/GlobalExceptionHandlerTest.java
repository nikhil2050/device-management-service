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

    @Test
    void handleDeviceInUseExceptionReturnsConflictProblemDetail() {
        ProblemDetail result = handler.handleDeviceInUseException(new DeviceInUseException("Device is in use"));

        assertEquals(HttpStatus.CONFLICT.value(), result.getStatus());
        assertEquals("Device in use", result.getTitle());
        assertEquals("Device is in use", result.getDetail());
    }

    @Test
    void handleIllegalArgumentExceptionReturnsBadRequestProblemDetail() {
        ProblemDetail result = handler.handleIllegalArgumentException(new IllegalArgumentException("Invalid state"));

        assertEquals(HttpStatus.BAD_REQUEST.value(), result.getStatus());
        assertEquals("Invalid request", result.getTitle());
        assertEquals("Invalid state", result.getDetail());
    }
}
