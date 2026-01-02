package com.sametakbal.courirertrackingsystem.service.distance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class HaversineDistanceCalculatorTest {

    private HaversineDistanceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new HaversineDistanceCalculator();
    }

    @Test
    @DisplayName("Same point should return 0 distance")
    void samePoint_shouldReturnZero() {
        double distance = calculator.calculate(40.9923307, 29.1244229, 40.9923307, 29.1244229);

        assertThat(distance).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Distance between two known points should be calculated correctly")
    void twoPoints_shouldCalculateCorrectDistance() {
        // Ataşehir MMM Migros to Novada MMM Migros
        // Expected distance approximately 1km
        double lat1 = 40.9923307;
        double lng1 = 29.1244229;
        double lat2 = 40.986106;
        double lng2 = 29.1161293;

        double distance = calculator.calculate(lat1, lng1, lat2, lng2);

        // Distance should be approximately 1000 meters (with some tolerance)
        assertThat(distance).isCloseTo(1000.0, within(200.0));
    }

    @Test
    @DisplayName("Short distance (within 100m) should be calculated correctly")
    void shortDistance_shouldBeCalculatedCorrectly() {
        // Two points very close to each other
        double lat1 = 40.9923307;
        double lng1 = 29.1244229;
        double lat2 = 40.9924; // Very slight change
        double lng2 = 29.1244;

        double distance = calculator.calculate(lat1, lng1, lat2, lng2);

        // Should be less than 100m
        assertThat(distance).isLessThan(100.0);
    }

    @Test
    @DisplayName("Long distance should be calculated correctly")
    void longDistance_shouldBeCalculatedCorrectly() {
        // Istanbul to Ankara (approximately 350km)
        double lat1 = 41.0082; // Istanbul
        double lng1 = 28.9784;
        double lat2 = 39.9334; // Ankara
        double lng2 = 32.8597;

        double distance = calculator.calculate(lat1, lng1, lat2, lng2);

        // Should be approximately 350km (350000m)
        assertThat(distance).isCloseTo(350_000.0, within(20_000.0));
    }

    @Test
    @DisplayName("Distance should be symmetric")
    void distance_shouldBeSymmetric() {
        double lat1 = 40.9923307;
        double lng1 = 29.1244229;
        double lat2 = 40.986106;
        double lng2 = 29.1161293;

        double distanceAB = calculator.calculate(lat1, lng1, lat2, lng2);
        double distanceBA = calculator.calculate(lat2, lng2, lat1, lng1);

        assertThat(distanceAB).isEqualTo(distanceBA);
    }

    @Test
    @DisplayName("Distance at equator should be calculated correctly")
    void equatorDistance_shouldBeCalculatedCorrectly() {
        // 1 degree of longitude at equator is approximately 111km
        double lat1 = 0.0;
        double lng1 = 0.0;
        double lat2 = 0.0;
        double lng2 = 1.0;

        double distance = calculator.calculate(lat1, lng1, lat2, lng2);

        assertThat(distance).isCloseTo(111_000.0, within(1_000.0));
    }
}
