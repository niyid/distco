package com.techducat.ibedc.util;

/**
 * Haversine-based geo utility.
 * Direct port of com.techducat.ibedc.util.GeoLocation.
 */
public class GeoLocation {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private GeoLocation() {}

    /**
     * Returns the great-circle distance in kilometres between two WGS84 points.
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Parses the "_"-delimited "lat,lon" point string saved by the Android app
     * and computes the total path length in kilometres.
     *
     * @param points e.g. "6.5244,3.3792_6.5246,3.3795_6.5250,3.3800"
     */
    public static double totalPathLengthKm(String points) {
        if (points == null || points.isBlank()) return 0.0;
        String[] segments = points.split("_");
        double total = 0.0;
        double prevLat = 0, prevLon = 0;
        boolean first = true;
        for (String seg : segments) {
            String[] parts = seg.split(",");
            if (parts.length != 2) continue;
            try {
                double lat = Double.parseDouble(parts[0].trim());
                double lon = Double.parseDouble(parts[1].trim());
                if (!first) {
                    total += distanceKm(prevLat, prevLon, lat, lon);
                }
                prevLat = lat;
                prevLon = lon;
                first = false;
            } catch (NumberFormatException ignored) {}
        }
        return total;
    }
}
