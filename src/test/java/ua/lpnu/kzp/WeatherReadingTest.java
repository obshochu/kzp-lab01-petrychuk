package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WeatherReadingTest {

    @Test
    void createsValidReadingWithBoundaryValuesAndFormatsToString() {
        WeatherReading reading = new DailyReading("2026-01-01", 0.0, 0.0, 1000.0, 0.0, 20.0);

        assertEquals("2026-01-01", reading.getDate());
        assertEquals(0.0, reading.getTemperature());
        assertEquals(0.0, reading.getHumidity());
        assertEquals(1000.0, reading.getPressure());
        assertEquals(0.0, reading.getWind());
        assertTrue(reading.toString().contains("2026-01-01"));
    }

    @Test
    void rejectsInvalidValuesInConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading(null, 10.0, 50.0, 1000.0, 5.0, 20.0));
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading("   ", 10.0, 50.0, 1000.0, 5.0, 20.0));
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading("2026-01-01", 10.0, 105.0, 1000.0, 5.0, 20.0));
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading("2026-01-01", 10.0, 50.0, 0.0, 5.0, 20.0));
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading("2026-01-01", 10.0, 50.0, 1000.0, -1.0, 20.0));
    }

    @Test
    void parsesValidCsvAndRejectsInvalidCsv() {
        WeatherReading parsed = WeatherReading.fromCsv("2026-01-02;12.5;65.0;1012.0;4.5");
        assertEquals("2026-01-02", parsed.getDate());
        assertEquals(12.5, parsed.getTemperature());

        assertThrows(IllegalArgumentException.class,
                () -> WeatherReading.fromCsv("2026-01-02;12.5;65.0"));
        assertThrows(IllegalArgumentException.class,
                () -> WeatherReading.fromCsv("2026-01-02;abc;65.0;1012.0;4.5"));
    }

    @Test
    void temperatureHumidityRecordStoresValuesAndEquality() {
        TemperatureHumidity first = new TemperatureHumidity(-2.4, 66.0);
        TemperatureHumidity second = new TemperatureHumidity(-2.4, 66.0);

        assertEquals(-2.4, first.minTemperature());
        assertEquals(66.0, first.averageHumidity());
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}