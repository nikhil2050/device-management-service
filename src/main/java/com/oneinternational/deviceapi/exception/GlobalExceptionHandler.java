package com.oneinternational.deviceapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/**
 * Global exception handler for the application.
 * Handle exceptions thrown by controllers and gives appropriate responses.
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DeviceNotFoudnException.class)
    public ProblemDetail handleDeviceNotFoundException(DeviceNotFoudnException ex) {
        return problem(HttpStatus.NOT_FOUND, "Device not found", ex.getMessage(), "device-not-found");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail, String type) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}
