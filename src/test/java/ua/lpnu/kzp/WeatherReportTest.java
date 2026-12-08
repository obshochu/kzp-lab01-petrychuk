package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Модульні тести потокових запитів {@link WeatherReport} для Варіанта 18.
 */
class WeatherReportTest {

    private final List<WeatherReading> sampleReadings = List.of(
            new DailyReading("2026-03-01", 12.5, 65.0, 1015.0, 10.0, 40.0),  // межа вітру == 10.0
            new StormReading("2026-03-05", 18.0, 82.0, 998.0, 14.5, 22.0),   // вітер > 10.0
            new DailyReading("2026-03-10", 18.0, 55.0, 1018.0, 5.2, 20.0),   // рівна темп. 18.0, пізніша дата
            new DailyReading("2026-04-02", -2.4, 70.0, 1020.0, 3.1, 60.0),   // найнижча темп. (відсіється у top-5)
            new StormReading("2026-04-12", 21.3, 76.0, 1001.0, 12.8, 19.0),  // вітер > 10.0
            new DailyReading("2026-04-15", 15.0, 60.0, 1012.0, 7.4, 30.0)    // 6-й запис для перевірки top-5
    );

    @Test
    void filtersByWindStrictlyAboveThresholdIncludingBoundary() {
        List<WeatherReading> windy = WeatherReport.filterByWindAbove(sampleReadings, 10.0);
        assertEquals(List.of("2026-03-05", "2026-04-12"), WeatherReport.extractDates(windy));
    }

    @Test
    void mapsReadingsToDatesPreservingOrder() {
        assertEquals(
                List.of("2026-03-01", "2026-03-05", "2026-03-10", "2026-04-02", "2026-04-12", "2026-04-15"),
                WeatherReport.extractDates(sampleReadings)
        );
    }

    @Test
    void groupsAverageTemperatureByMonth() {
        Map<String, Double> byMonth = WeatherReport.averageTemperatureByMonth(sampleReadings);
        assertEquals(2, byMonth.size());
        assertEquals((12.5 + 18.0 + 18.0) / 3.0, byMonth.get("2026-03"), 1e-6);
        assertEquals((-2.4 + 21.3 + 15.0) / 3.0, byMonth.get("2026-04"), 1e-6);
    }

    @Test
    void computesTemperatureSummaryStatisticsAndMatchesLegacyLoop() {
        DoubleSummaryStatistics stats = WeatherReport.temperatureStatistics(sampleReadings);

        double legacySum = 0.0;
        double legacyMin = Double.POSITIVE_INFINITY;
        double legacyMax = Double.NEGATIVE_INFINITY;
        for (WeatherReading r : sampleReadings) {
            legacySum += r.getTemperature();
            legacyMin = Math.min(legacyMin, r.getTemperature());
            legacyMax = Math.max(legacyMax, r.getTemperature());
        }

        assertEquals(6, stats.getCount());
        assertEquals(legacyMin, stats.getMin(), 1e-6);
        assertEquals(legacyMax, stats.getMax(), 1e-6);
        assertEquals(legacySum, stats.getSum(), 1e-6);
        assertEquals(legacySum / 6.0, stats.getAverage(), 1e-6);
    }

    @Test
    void selectsTopNWithSecondaryDateComparatorAndHandlesEdgeLimits() {
        List<WeatherReading> top5 = WeatherReport.topByTemperature(sampleReadings, 5);
        assertEquals(
                List.of("2026-04-12", "2026-03-05", "2026-03-10", "2026-04-15", "2026-03-01"),
                WeatherReport.extractDates(top5)
        );
        assertEquals(List.of(), WeatherReport.topByTemperature(sampleReadings, 0));
        assertEquals(6, WeatherReport.topByTemperature(sampleReadings, 20).size());
        assertThrows(IllegalArgumentException.class,
                () -> WeatherReport.topByTemperature(sampleReadings, -1));
    }

    @Test
    void findsReadingByDateAndHandlesDuplicatesAndMissing() {
        WeatherReading first = new DailyReading("2026-05-01", 14.0, 50.0, 1013.0, 4.0, 10.0);
        WeatherReading duplicate = new DailyReading("2026-05-01", 16.0, 55.0, 1012.0, 5.0, 20.0);
        List<WeatherReading> withDup = List.of(first, duplicate);

        Optional<WeatherReading> found = WeatherReport.findByDate(withDup, "2026-05-01");
        assertTrue(found.isPresent());
        assertEquals(14.0, found.get().getTemperature(), 1e-6);
        assertEquals(1L, WeatherReport.countUnique(withDup));

        assertTrue(WeatherReport.findByDate(sampleReadings, "2099-01-01").isEmpty());
    }

    @Test
    void handlesEmptyInputAndDoesNotMutateSourceList() {
        List<WeatherReading> snapshot = List.copyOf(sampleReadings);
        WeatherReport.filterByWindAbove(sampleReadings, 10.0);
        WeatherReport.extractDates(sampleReadings);
        WeatherReport.averageTemperatureByMonth(sampleReadings);
        WeatherReport.temperatureStatistics(sampleReadings);
        WeatherReport.topByTemperature(sampleReadings, 5);
        WeatherReport.findByDate(sampleReadings, "2026-03-01");
        assertEquals(snapshot, sampleReadings);

        assertTrue(WeatherReport.filterByWindAbove(List.of(), 10.0).isEmpty());
        assertTrue(WeatherReport.extractDates(List.of()).isEmpty());
        assertTrue(WeatherReport.averageTemperatureByMonth(List.of()).isEmpty());
        assertEquals(0L, WeatherReport.temperatureStatistics(List.of()).getCount());
        assertTrue(WeatherReport.topByTemperature(List.of(), 5).isEmpty());
        assertTrue(WeatherReport.findByDate(List.of(), "2026-03-01").isEmpty());
    }
}