package com.oneinternational.deviceapi.controller;

import com.oneinternational.deviceapi.domain.Device;
import com.oneinternational.deviceapi.domain.DeviceState;
import com.oneinternational.deviceapi.dto.DeviceRequest;
import com.oneinternational.deviceapi.dto.DeviceResponse;
import com.oneinternational.deviceapi.exception.DeviceNotFoudnException;
import com.oneinternational.deviceapi.repository.DeviceRepository;
import com.oneinternational.deviceapi.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller class for Devices
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
@RestController
@RequestMapping("/v1/api/devices")
public class DeviceController {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private DeviceService deviceService;

    /**
     * 1. Create a new device.
     *
     * @param deviceRequest the device request payload
     * @return the created device response
     */
    @PostMapping
    public ResponseEntity<DeviceResponse> createDevice(@Valid @RequestBody DeviceRequest deviceRequest) {

        Device savedDevice = deviceService.createDevice(deviceRequest);

        return  ResponseEntity.status(HttpStatus.CREATED)
                .body(DeviceResponse.fromDeviceEntity(savedDevice));
    }

    /**
     * 2. Fully and/or partially update an existing device.
     *
     * @param id the unique identifier of the device
     * @return the device response
     */
    @PutMapping("/{id}")
    public ResponseEntity<DeviceResponse> updateDevice(
            @PathVariable UUID id, @Valid @RequestBody DeviceRequest deviceRequest) {
        Device updatedDevice = deviceService.updateDevice(id, deviceRequest);
        return ResponseEntity.status(HttpStatus.OK)
                .body(DeviceResponse.fromDeviceEntity(updatedDevice));
    }

    /**
     * 3. Fetch a single device
     *
     * @param id the UUID of the device
     * @return the device response if found, or null if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<DeviceResponse> getDevice(@PathVariable UUID id) {

        Device device = deviceService.getDeviceById(id);
        return ResponseEntity.ok(DeviceResponse.fromDeviceEntity(device));
    }

    /**
     * 4. Fetch all devices
     * 5. & 6. Fetch devices by brand and/or state
     *
     * @param brand the brand of the device
     * @param state the state of the device
     * @return the device response if found or null if not found
     */
    @GetMapping
    public ResponseEntity<List<DeviceResponse>> getDevices(
            @RequestParam(name = "brand", required = false) String brand,
            @RequestParam(name="state", required = false) String state) {

        List<DeviceResponse> deviceResponses
                = deviceService.getDevices(brand, state)
                    .stream()
                    .map(DeviceResponse::fromDeviceEntity)
                    .toList();
        return ResponseEntity.ok(deviceResponses);
    }

    /**
     * 7. Delete a single device
     *
     * @param id the UUID of the device
     * @return a response indicating the deletion status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity deleteDevice(@PathVariable UUID id) {
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }



}