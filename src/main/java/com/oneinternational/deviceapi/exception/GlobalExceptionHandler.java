package com.oneinternational.deviceapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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

    @ExceptionHandler(DeviceInUseException.class)
    public ProblemDetail handleDeviceInUseException(DeviceInUseException ex) {
        return problem(HttpStatus.CONFLICT, "Device in use", ex.getMessage(), "device-in-use");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", ex.getMessage(), "invalid-request");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail, String type) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}
