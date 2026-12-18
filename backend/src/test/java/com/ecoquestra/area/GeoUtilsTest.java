package com.ecoquestra.area;

import com.ecoquestra.common.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeoUtilsTest {

    @Test
    void acceptsChennaiCoordinates() {
        assertTrue(GeoUtils.isWithinChennai(13.0827, 80.2707));
    }

    @Test
    void rejectsCoordinatesOutsideChennai() {
        assertFalse(GeoUtils.isWithinChennai(12.9, 79.9));
        assertThrows(BadRequestException.class,
                () -> GeoUtils.validateChennaiCoordinates(12.0, 80.0, "GPS"));
    }

    @Test
    void calculatesPinDistance() {
        assertTrue(GeoUtils.haversineMeters(13.0827, 80.2707, 13.0828, 80.2708) < 100);
    }
}
