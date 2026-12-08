package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Модульні тести класу-сутності WeatherReading та record TemperatureHumidity. */
class WeatherReadingTest {

    @Test
    void constructorCreatesValidReadingWithBoundaryValues() {
        WeatherReading reading = new WeatherReading("2026-09-01", 0.0, 0.0, 750.0, 0.0);
        assertEquals("2026-09-01", reading.getDate());
        assertEquals(0.0, reading.getTemperature(), 0.0001);
        assertEquals(0.0, reading.getHumidity(), 0.0001);
        assertEquals(750.0, reading.getPressure(), 0.0001);
        assertEquals(0.0, reading.getWind(), 0.0001);
        assertTrue(reading.toString().contains("2026-09-01"));
    }

    @Test
    void constructorRejectsInvalidValues() {
        assertThrows(NullPointerException.class,
                () -> new WeatherReading(null, 15.0, 50.0, 755.0, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> new WeatherReading("   ", 15.0, 50.0, 755.0, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> new WeatherReading("2026-09-01", 15.0, 105.0, 755.0, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> new WeatherReading("2026-09-01", 15.0, 50.0, 0.0, -2.0));
    }

    @Test
    void fromCsvParsesValidLineAndRejectsInvalidLines() {
        WeatherReading reading = WeatherReading.fromCsv("2026-09-02; -2.4; 82.5; 762.0; 11.8");
        assertEquals("2026-09-02", reading.getDate());
        assertEquals(-2.4, reading.getTemperature(), 0.0001);
        assertEquals(82.5, reading.getHumidity(), 0.0001);

        assertThrows(IllegalArgumentException.class,
                () -> WeatherReading.fromCsv("2026-09-02; -2.4; 82.5"));
        assertThrows(IllegalArgumentException.class,
                () -> WeatherReading.fromCsv("2026-09-02; помилка; 82.5; 762.0; 11.8"));
    }

    @Test
    void recordEqualityAndAccessorsWorkCorrectly() {
        TemperatureHumidity first = new TemperatureHumidity(-2.4, 66.0);
        TemperatureHumidity second = new TemperatureHumidity(-2.4, 66.0);
        assertEquals(first, second);
        assertEquals(-2.4, first.minTemperature(), 0.0001);
        assertEquals(66.0, first.averageHumidity(), 0.0001);
    }
}