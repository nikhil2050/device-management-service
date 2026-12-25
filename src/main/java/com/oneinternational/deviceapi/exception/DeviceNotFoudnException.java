package com.oneinternational.deviceapi.exception;


import java.util.UUID;

/**
 * Exception class to handle Device not found
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
public class DeviceNotFoudnException extends RuntimeException {

    public DeviceNotFoudnException(UUID id) {
        super("Device of ID :: " + id + " not found!!");
    }

}
