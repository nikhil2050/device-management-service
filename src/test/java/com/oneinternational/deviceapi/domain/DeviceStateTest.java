package com.oneinternational.deviceapi.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeviceStateTest {

    @Test
    void containsExpectedStatesInOrder() {
        assertArrayEquals(
                new DeviceState[]{DeviceState.AVAILABLE, DeviceState.IN_USE, DeviceState.INACTIVE},
                DeviceState.values());
    }

    @Test
    void valueOfParsesValidStateName() {
        assertEquals(DeviceState.IN_USE, DeviceState.valueOf("IN_USE"));
    }

    @Test
    void valueOfThrowsForUnknownState() {
        assertThrows(IllegalArgumentException.class, () -> DeviceState.valueOf("SOMETHING_RANDOM"));
    }
}
