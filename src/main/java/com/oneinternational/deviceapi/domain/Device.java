package com.oneinternational.deviceapi.domain;

import com.oneinternational.deviceapi.exception.DeviceInUseException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity class for Device
 * @author Nikhil K.
 * @version 1.0
 * @since 2026-12-22
 */
@Entity
@Table(name="devices")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceState state;

    @Column(name = "creation_time", nullable = false, updatable = false)
    private Instant creationTime;

    protected Device() {
        // Default constructor for JPA
    }
    public Device(String name, String brand, DeviceState state) {
        this.name = name;
        this.brand = brand;
        this.state = state;
        this.creationTime = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public DeviceState getState() {
        return state;
    }

    public Instant getCreationTime() {
        return creationTime;
    }

    /**
     * No regular setter. Renames the device. Rejected while IN_USE, unless the name is unchanged.
     */
    public void changeName(String name, DeviceState oldState, DeviceState newState) {
        if(state == DeviceState.IN_USE) {
            throw new DeviceInUseException("Cannot change the name of a device that is currently IN_USE.");
        }
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name cannot be null or blank.");
        }
        this.name = name;
    }

    public void changeBrand(String brand, DeviceState oldState, DeviceState newState) {
        if(newState == DeviceState.IN_USE) {
            throw new DeviceInUseException("Cannot change the name of a device that is currently IN_USE.");
        }
        if(brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Device name cannot be null or blank.");
        }
        this.brand = brand;
    }

    public void setState(DeviceState state) {
        this.state = state;
    }
}
