package com.oneinternational.deviceapi.controller;

import com.oneinternational.deviceapi.constant.TestConstants;
import com.oneinternational.deviceapi.domain.Device;
import com.oneinternational.deviceapi.domain.DeviceState;
import com.oneinternational.deviceapi.dto.DeviceRequest;
import com.oneinternational.deviceapi.exception.DeviceInUseException;
import com.oneinternational.deviceapi.exception.DeviceNotFoudnException;
import com.oneinternational.deviceapi.exception.GlobalExceptionHandler;
import com.oneinternational.deviceapi.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DeviceControllerTest {

    @Mock
    private DeviceService deviceService;

    @InjectMocks
    private DeviceController deviceController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(deviceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Device deviceWithId(String name, String brand, DeviceState state) {
        Device device = new Device(name, brand, state);
        ReflectionTestUtils.setField(device, "id", UUID.randomUUID());
        return device;
    }

    @Test
    void createDeviceReturnsCreatedResponse() throws Exception {
        Device saved = deviceWithId(TestConstants.PIXEL9, TestConstants.GOOGLE, DeviceState.AVAILABLE);
        when(deviceService.createDevice(new DeviceRequest("Pixel 9", "Google", "AVAILABLE")))
                .thenReturn(saved);

        mockMvc.perform(post("/v1/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pixel 9\",\"brand\":\"Google\",\"state\":\"AVAILABLE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(saved.getId().toString()))
                .andExpect(jsonPath("$.name").value("Pixel 9"))
                .andExpect(jsonPath("$.brand").value("Google"))
                .andExpect(jsonPath("$.state").value("AVAILABLE"))
                .andExpect(jsonPath("$.creationTime").exists());

        verify(deviceService).createDevice(new DeviceRequest(TestConstants.PIXEL9, TestConstants.GOOGLE, "AVAILABLE"));
    }

    @Test
    void createDeviceWithMalformedJsonReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/v1/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-valid-json"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(deviceService);
    }

    @Test
    void createDeviceWithMissingBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/v1/api/devices")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(deviceService);
    }

    @Test
    void createDeviceWhenServiceFailsPropagatesUnhandledException() {
        when(deviceService.createDevice(any(DeviceRequest.class)))
                .thenThrow(new RuntimeException("Error occurred while creating device: invalid"));

        jakarta.servlet.ServletException exception = assertThrows(
                jakarta.servlet.ServletException.class,
                () -> mockMvc.perform(post("/v1/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pixel 9\",\"brand\":\"Google\",\"state\":\"AVAILABLE\"}")));

        assertTrue(exception.getCause() instanceof RuntimeException);
    }


    @Test
    void updateDeviceReturnsUpdatedDevice() throws Exception {
        Device updated = deviceWithId(TestConstants.GALAXY24, TestConstants.GOOGLE, DeviceState.AVAILABLE);
        UUID id = UUID.randomUUID();
        when(deviceService.updateDevice(id, new DeviceRequest(TestConstants.GALAXY24, TestConstants.GOOGLE, TestConstants.AVAILABLE)))
                .thenReturn(updated);

        mockMvc.perform(put("/v1/api/devices/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Galaxy S24\",\"brand\":\"Google\",\"state\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(updated.getId().toString()))
                .andExpect(jsonPath("$.name").value(TestConstants.GALAXY24))
                .andExpect(jsonPath("$.brand").value(TestConstants.GOOGLE))
                .andExpect(jsonPath("$.state").value(TestConstants.AVAILABLE));
    }

    @Test
    void updateDeviceReturnsNotFoundWhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        when(deviceService.updateDevice(eq(id), any(DeviceRequest.class)))
                .thenThrow(new DeviceNotFoudnException(id));

        mockMvc.perform(put("/v1/api/devices/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pixel 9\",\"brand\":\"Google\",\"state\":\"AVAILABLE\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Device not found"));
    }

    @Test
    void updateDeviceReturnsConflictWhenDeviceInUse() throws Exception {
        UUID id = UUID.randomUUID();
        when(deviceService.updateDevice(eq(id), any(DeviceRequest.class)))
                .thenThrow(new DeviceInUseException("Cannot change the name of a device that is currently IN_USE."));

        mockMvc.perform(put("/v1/api/devices/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pixel 10\",\"brand\":\"Google\",\"state\":\"IN_USE\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Device in use"))
                .andExpect(jsonPath("$.detail").value("Cannot change the name of a device that is currently IN_USE."));
    }


    @Test
    void getDeviceReturnsFoundDevice() throws Exception {
        Device device = deviceWithId("Pixel 9", "Google", DeviceState.AVAILABLE);
        when(deviceService.getDeviceById(device.getId())).thenReturn(device);

        mockMvc.perform(get("/v1/api/devices/{id}", device.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(device.getId().toString()))
                .andExpect(jsonPath("$.name").value("Pixel 9"))
                .andExpect(jsonPath("$.brand").value("Google"))
                .andExpect(jsonPath("$.state").value("AVAILABLE"))
                .andExpect(jsonPath("$.creationTime").exists());

        verify(deviceService).getDeviceById(device.getId());
    }

    @Test
    void getDeviceReturnsNotFoundWhenServiceThrows() throws Exception {
        UUID id = UUID.randomUUID();
        when(deviceService.getDeviceById(id)).thenThrow(new DeviceNotFoudnException(id));

        mockMvc.perform(get("/v1/api/devices/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Device not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Device of ID :: " + id + " not found!!"));
    }

    @Test
    void getDeviceWithInvalidUuidReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/v1/api/devices/not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(deviceService);
    }

    @Test
    void getDevicesWithoutFiltersReturnsAllDevices() throws Exception {
        Device first = deviceWithId(TestConstants.PIXEL9, TestConstants.GOOGLE, DeviceState.AVAILABLE);
        Device second = deviceWithId(TestConstants.GALAXY24, TestConstants.SAMSUNG, DeviceState.IN_USE);
        when(deviceService.getDevices(null, null)).thenReturn(List.of(first, second));

        mockMvc.perform(get("/v1/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value(TestConstants.PIXEL9))
                .andExpect(jsonPath("$[0].brand").value(TestConstants.GOOGLE))
                .andExpect(jsonPath("$[0].state").value(TestConstants.AVAILABLE))
                .andExpect(jsonPath("$[1].name").value(TestConstants.GALAXY24))
                .andExpect(jsonPath("$[1].brand").value(TestConstants.SAMSUNG))
                .andExpect(jsonPath("$[1].state").value(TestConstants.IN_USE));

        verify(deviceService).getDevices(null, null);
    }

    @Test
    void getDevicesWithNoMatchesReturnsEmptyList() throws Exception {
        when(deviceService.getDevices(null, null)).thenReturn(List.of());

        mockMvc.perform(get("/v1/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getDevicesByBrandReturnsFilteredDevices() throws Exception {
        Device device = deviceWithId("Pixel 9", "Google", DeviceState.AVAILABLE);
        when(deviceService.getDevices("Google", null)).thenReturn(List.of(device));

        mockMvc.perform(get("/v1/api/devices").param("brand", "Google"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].brand").value("Google"));

        verify(deviceService).getDevices("Google", null);
    }

    @Test
    void getDevicesByStateReturnsFilteredDevices() throws Exception {
        Device device = deviceWithId("Galaxy S24", "Samsung", DeviceState.IN_USE);
        when(deviceService.getDevices(null, "IN_USE")).thenReturn(List.of(device));

        mockMvc.perform(get("/v1/api/devices").param("state", "IN_USE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].state").value("IN_USE"));

        verify(deviceService).getDevices(null, "IN_USE");
    }

    @Test
    void getDevicesByBrandAndStatePassesBothFilters() throws Exception {
        Device device = deviceWithId(TestConstants.PIXEL9, "Google", DeviceState.AVAILABLE);
        when(deviceService.getDevices("Google", "AVAILABLE")).thenReturn(List.of(device));

        mockMvc.perform(get("/v1/api/devices")
                        .param("brand", "Google")
                        .param("state", "AVAILABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].brand").value("Google"))
                .andExpect(jsonPath("$[0].state").value("AVAILABLE"));

        verify(deviceService).getDevices("Google", "AVAILABLE");
    }

    @Test
    void deleteDeviceReturnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/v1/api/devices/{id}", id))
                .andExpect(status().isNoContent());

        verify(deviceService).deleteDevice(id);
    }

    @Test
    void deleteDeviceReturnsNotFoundWhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new DeviceNotFoudnException(id))
                .when(deviceService).deleteDevice(id);

        mockMvc.perform(delete("/v1/api/devices/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Device not found"));
    }
}
