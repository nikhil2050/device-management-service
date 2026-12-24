package com.oneinternational.deviceapi.service;

import com.oneinternational.deviceapi.domain.Device;
import com.oneinternational.deviceapi.domain.DeviceState;
import com.oneinternational.deviceapi.dto.DeviceRequest;
import com.oneinternational.deviceapi.exception.DeviceNotFoudnException;
import com.oneinternational.deviceapi.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service class for Devices
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
@Service
public class DeviceService {
    public static final String FETCHING_DEVICE_BY_BRAND_AND_STATE_IS_NOT_SUPPORTED_YET = "Fetching device by brand and state is not supported yet.";

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    /**
     * Service method to - Create a new device.
     *
     * @param deviceRequest the device request payload
     * @return the created device entity
     */
    public Device createDevice(DeviceRequest deviceRequest) {
        try {

            Device requestDevice = new Device(
                    deviceRequest.name(), deviceRequest.brand(), DeviceState.valueOf(deviceRequest.state()));

            return deviceRepository.save(requestDevice);

        } catch (Exception e) {
            throw new RuntimeException("Error occurred while creating device: " + e.getMessage(), e);
        }
    }

    /**
     * Service method to - Fetch a device by its ID.
     * Update only if thenew fields are passed in the request.
     *
     * ## CONSIDERATIONS:
     * 1. If multiple fields for a device is updated along with state change
     *      from "IN_USE" to "AVAILABLE" or "INACTIVE", then ONLY the device status will be updated initially.
     * 2. On executing this same cUrl request again, device status in DB is "AVAILABLE" or "INACTIVE".
     *      Now, the other fields will be updated.
     *
     * @param id the unique identifier of the device
     * @return the device entity
     * @throws DeviceNotFoudnException if the device with the given ID does not exist
     */
    @Transactional
    public Device updateDevice(UUID id, DeviceRequest deviceRequest) {
        Device existingDevice = getDeviceById(id);

        DeviceState requestedState = null;
        if (deviceRequest.state() != null && !deviceRequest.state().isBlank()) {
            requestedState = DeviceState.valueOf(deviceRequest.state());
        }

        if (requestedState != null && !requestedState.equals(existingDevice.getState())) {
            existingDevice.setState(requestedState);
            return existingDevice;
        }

        DeviceState effectiveNewState = requestedState != null ? requestedState : existingDevice.getState();

        if (deviceRequest.name() != null && !deviceRequest.name().isBlank()
                && !deviceRequest.name().equals(existingDevice.getName())) {
            existingDevice.changeName(deviceRequest.name(), existingDevice.getState(), effectiveNewState);
        }

        if (deviceRequest.brand() != null && !deviceRequest.brand().isBlank()
                && !deviceRequest.brand().equals(existingDevice.getBrand())) {
            existingDevice.changeBrand(deviceRequest.brand(), existingDevice.getState(), effectiveNewState);
        }

        return existingDevice;
    }

    public Device getDeviceById(UUID id) {
        return deviceRepository.findById(id).orElseThrow(() -> new DeviceNotFoudnException(id));
    }

    /**
     * Fetch devices based on passed parameters.
     * If both parameters are null, it fetches all devices.
     *
     * @param brand the brand of the device (optional)
     * @param state the state of the device (optional)
     * @return a list of devices matching the criteria
     */
    public List<Device> getDevices(String brand, String state) {

        if(brand!=null && state!=null) {
            // Futurescope implementation
//            return deviceRepository.findByBrandAndState(brand, state);
            throw new UnsupportedOperationException(FETCHING_DEVICE_BY_BRAND_AND_STATE_IS_NOT_SUPPORTED_YET);

        } else if(brand!=null) {
            return deviceRepository.findByBrand(brand);

        } else if(state!=null) {
            return deviceRepository.findByState(DeviceState.valueOf(state));

        } else {
            return deviceRepository.findAll();
        }
    }

    /**
     * Delete a device by its ID.
     *
     * @param id the UUID of the device to be deleted
     * @throws DeviceNotFoudnException if the device with the given ID does not exist
     */
    public void deleteDevice(UUID id) {
        deviceRepository.deleteById(id);
    }



}
