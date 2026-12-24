package com.oneinternational.deviceapi.service;

import com.oneinternational.deviceapi.domain.Device;
import com.oneinternational.deviceapi.domain.DeviceState;
import com.oneinternational.deviceapi.dto.DeviceRequest;
import com.oneinternational.deviceapi.exception.DeviceInUseException;
import com.oneinternational.deviceapi.exception.DeviceNotFoudnException;
import com.oneinternational.deviceapi.repository.DeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.oneinternational.deviceapi.constant.TestConstants.AVAILABLE;
import static com.oneinternational.deviceapi.constant.TestConstants.DATABASE_UNAVAILABLE_MESSAGE;
import static com.oneinternational.deviceapi.constant.TestConstants.GALAXY24;
import static com.oneinternational.deviceapi.constant.TestConstants.GOOGLE;
import static com.oneinternational.deviceapi.constant.TestConstants.INVALID_STATE;
import static com.oneinternational.deviceapi.constant.TestConstants.IN_USE;
import static com.oneinternational.deviceapi.constant.TestConstants.PIXEL9;
import static com.oneinternational.deviceapi.constant.TestConstants.SAMSUNG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    void createDeviceBuildsEntityFromRequestAndSavesIt() {
        DeviceRequest request = new DeviceRequest(PIXEL9, GOOGLE, AVAILABLE);
        when(deviceRepository.save(any(Device.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Device result = deviceService.createDevice(request);

        ArgumentCaptor<Device> captor = ArgumentCaptor.forClass(Device.class);
        verify(deviceRepository).save(captor.capture());
        Device saved = captor.getValue();

        assertEquals(PIXEL9, saved.getName());
        assertEquals(GOOGLE, saved.getBrand());
        assertEquals(DeviceState.AVAILABLE, saved.getState());
        assertNotNull(saved.getCreationTime());

        assertEquals(PIXEL9, result.getName());
        assertEquals(GOOGLE, result.getBrand());
        assertEquals(DeviceState.AVAILABLE, result.getState());
    }

    @Test
    void createDeviceReturnsEntityReturnedByRepository() {
        Device persisted = new Device(GALAXY24, SAMSUNG, DeviceState.IN_USE);
        UUID id = UUID.randomUUID();
        org.springframework.test.util.ReflectionTestUtils.setField(persisted, "id", id);
        DeviceRequest request = new DeviceRequest(GALAXY24, SAMSUNG, IN_USE);
        when(deviceRepository.save(any(Device.class))).thenReturn(persisted);

        Device result = deviceService.createDevice(request);

        assertSame(persisted, result);
        assertEquals(id, result.getId());
    }

    @Test
    void createDeviceWithInvalidStateWrapsIllegalArgumentException() {
        DeviceRequest request = new DeviceRequest(PIXEL9, GOOGLE, INVALID_STATE);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> deviceService.createDevice(request));

        assertTrue(exception.getMessage().startsWith("Error occurred while creating device:"));
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        verifyNoInteractions(deviceRepository);
    }

    @Test
    void createDeviceWrapsRepositoryFailure() {
        DeviceRequest request = new DeviceRequest(PIXEL9, GOOGLE, AVAILABLE);
        when(deviceRepository.save(any(Device.class)))
                .thenThrow(new IllegalStateException(DATABASE_UNAVAILABLE_MESSAGE));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> deviceService.createDevice(request));

        assertTrue(exception.getMessage().contains(DATABASE_UNAVAILABLE_MESSAGE));
        assertTrue(exception.getCause() instanceof IllegalStateException);
    }

    @Test
    void getDeviceByIdReturnsDeviceWhenFound() {
        UUID id = UUID.randomUUID();
        Device device = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(device));

        Device result = deviceService.getDeviceById(id);

        assertSame(device, result);
        verify(deviceRepository).findById(id);
    }

    @Test
    void getDeviceByIdThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(deviceRepository.findById(id)).thenReturn(Optional.empty());

        DeviceNotFoudnException exception = assertThrows(DeviceNotFoudnException.class,
                () -> deviceService.getDeviceById(id));

        assertTrue(exception.getMessage().contains(id.toString()));
    }

    @Test
    void getDevicesWithNoFiltersReturnsAllDevices() {
        List<Device> devices = List.of(
                new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE),
                new Device(GALAXY24, SAMSUNG, DeviceState.IN_USE));
        when(deviceRepository.findAll()).thenReturn(devices);

        List<Device> result = deviceService.getDevices(null, null);

        assertSame(devices, result);
        verify(deviceRepository).findAll();
        verify(deviceRepository, never()).findByBrand(any());
        verify(deviceRepository, never()).findByState(any());
    }

    @Test
    void getDevicesWithNoFiltersReturnsEmptyListWhenRepositoryEmpty() {
        when(deviceRepository.findAll()).thenReturn(Collections.emptyList());

        List<Device> result = deviceService.getDevices(null, null);

        assertTrue(result.isEmpty());
        verify(deviceRepository).findAll();
    }

    @Test
    void getDevicesByBrandDelegatesToFindByBrand() {
        List<Device> devices = List.of(new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE));
        when(deviceRepository.findByBrand(GOOGLE)).thenReturn(devices);

        List<Device> result = deviceService.getDevices(GOOGLE, null);

        assertSame(devices, result);
        verify(deviceRepository).findByBrand(GOOGLE);
        verify(deviceRepository, never()).findAll();
        verify(deviceRepository, never()).findByState(any());
    }

    @Test
    void getDevicesByStateParsesEnumAndDelegatesToFindByState() {
        List<Device> devices = List.of(new Device(PIXEL9, GOOGLE, DeviceState.IN_USE));
        when(deviceRepository.findByState(DeviceState.IN_USE)).thenReturn(devices);

        List<Device> result = deviceService.getDevices(null, IN_USE);

        assertSame(devices, result);
        verify(deviceRepository).findByState(DeviceState.IN_USE);
        verify(deviceRepository, never()).findAll();
        verify(deviceRepository, never()).findByBrand(any());
    }

    @Test
    void getDevicesWithInvalidStateThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> deviceService.getDevices(null, INVALID_STATE));

        verifyNoInteractions(deviceRepository);
    }

    @Test
    void getDevicesWithBrandAndStateCurrentlyUnsupported() {
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
                () -> deviceService.getDevices(GOOGLE, AVAILABLE));

        assertTrue(exception.getMessage().contains(
                DeviceService.FETCHING_DEVICE_BY_BRAND_AND_STATE_IS_NOT_SUPPORTED_YET));
        verifyNoInteractions(deviceRepository);
    }

    @Test
    void updateDeviceChangesStateFirstAndReturnsImmediately() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        Device result = deviceService.updateDevice(id, new DeviceRequest(GALAXY24, SAMSUNG, IN_USE));

        assertEquals(DeviceState.IN_USE, result.getState());
        assertEquals(PIXEL9, result.getName());
        assertEquals(GOOGLE, result.getBrand());
    }

    @Test
    void updateDeviceUpdatesNameAndBrandWhenStateIsUnchanged() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        Device result = deviceService.updateDevice(id,
                new DeviceRequest(GALAXY24, SAMSUNG, AVAILABLE));

        assertEquals(GALAXY24, result.getName());
        assertEquals(SAMSUNG, result.getBrand());
        assertEquals(DeviceState.AVAILABLE, result.getState());
    }

    @Test
    void updateDeviceSupportsPartialNameUpdateWithoutState() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        Device result = deviceService.updateDevice(id, new DeviceRequest(GALAXY24, null, null));

        assertEquals(GALAXY24, result.getName());
        assertEquals(GOOGLE, result.getBrand());
    }

    @Test
    void updateDeviceSupportsPartialBrandUpdateWithoutState() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        Device result = deviceService.updateDevice(id, new DeviceRequest(null, SAMSUNG, null));

        assertEquals(PIXEL9, result.getName());
        assertEquals(SAMSUNG, result.getBrand());
    }

    @Test
    void updateDeviceRejectsNameChangeWhileInUse() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.IN_USE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        assertThrows(DeviceInUseException.class,
                () -> deviceService.updateDevice(id, new DeviceRequest(GALAXY24, null, IN_USE)));
    }

    @Test
    void updateDeviceRejectsInvalidState() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> deviceService.updateDevice(id, new DeviceRequest(PIXEL9, GOOGLE, INVALID_STATE)));
    }

    @Test
    void updateDeviceThrowsWhenDeviceNotFound() {
        UUID id = UUID.randomUUID();
        when(deviceRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(DeviceNotFoudnException.class,
                () -> deviceService.updateDevice(id, new DeviceRequest(PIXEL9, GOOGLE, AVAILABLE)));
    }

    @Test
    void deleteDeviceDeletesExistingDevice() {
        UUID id = UUID.randomUUID();
        Device existing = new Device(PIXEL9, GOOGLE, DeviceState.AVAILABLE);
        when(deviceRepository.findById(id)).thenReturn(Optional.of(existing));

        deviceService.deleteDevice(id);

        verify(deviceRepository).deleteById(id);
    }

    @Test
    void deleteDeviceThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(deviceRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(DeviceNotFoudnException.class, () -> deviceService.deleteDevice(id));

        verify(deviceRepository, never()).deleteById(any());
    }
}
