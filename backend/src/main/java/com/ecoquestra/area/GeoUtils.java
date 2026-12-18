package com.ecoquestra.area;

import com.ecoquestra.common.BadRequestException;

public final class GeoUtils {
    public static final double CHENNAI_MIN_LAT = 12.8;
    public static final double CHENNAI_MAX_LAT = 13.3;
    public static final double CHENNAI_MIN_LNG = 80.0;
    public static final double CHENNAI_MAX_LNG = 80.35;

    private static final double EARTH_RADIUS_METERS = 6371000.0;

    private GeoUtils() {
    }

    public static double haversineMeters(double lat1, double lng1, double lat2, double lng2) {
        double latDistance = Math.toRadians(lat2 - lat1);
        double lngDistance = Math.toRadians(lng2 - lng1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);
        return EARTH_RADIUS_METERS * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public static boolean isWithinChennai(double lat, double lng) {
        return lat >= CHENNAI_MIN_LAT && lat <= CHENNAI_MAX_LAT
                && lng >= CHENNAI_MIN_LNG && lng <= CHENNAI_MAX_LNG;
    }

    public static void validateChennaiCoordinates(double lat, double lng, String label) {
        if (!isWithinChennai(lat, lng)) {
            throw new BadRequestException(label + " coordinates must be inside Chennai");
        }
    }
}
