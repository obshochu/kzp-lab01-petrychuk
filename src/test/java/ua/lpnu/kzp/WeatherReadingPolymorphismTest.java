package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class WeatherReadingPolymorphismTest {

    @Test
    void subtypesCalculateDangerIndexDifferently() {
        WeatherReading daily = new DailyReading("2026-10-01", 15.0, 60.0, 1012.0, 10.0, 40.0);
        WeatherReading storm = new StormReading("2026-10-01", 15.0, 60.0, 1012.0, 10.0, 18.0);

        assertNotEquals(daily.dangerIndex(), storm.dangerIndex());
        assertTrue(storm.dangerIndex() > daily.dangerIndex());
    }

    @Test
    void equalObjectsHaveSameHashCodeAndOneSetEntry() {
        WeatherReading first = new DailyReading("2026-10-02", 12.0, 55.0, 1015.0, 4.0, 10.0);
        WeatherReading second = new DailyReading("2026-10-02", 18.0, 70.0, 1010.0, 6.0, 80.0);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        Set<WeatherReading> unique = new HashSet<>();
        unique.add(first);
        unique.add(second);
        assertEquals(1, unique.size());
    }

    @Test
    void differentSubtypesAreNotEqualEvenOnSameDate() {
        WeatherReading daily = new DailyReading("2026-10-03", 10.0, 70.0, 1005.0, 5.0, 50.0);
        WeatherReading storm = new StormReading("2026-10-03", 10.0, 70.0, 985.0, 20.0, 28.0);

        assertNotEquals(daily, storm);
    }

    @Test
    void subtypeRejectsInvalidSpecificFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading("2026-10-04", 10.0, 50.0, 1010.0, 5.0, 105.0));
        assertThrows(IllegalArgumentException.class,
                () -> new StormReading("2026-10-04", 10.0, 50.0, 990.0, 20.0, 15.0));
    }

    @Test
    void baseTypeRejectsInvalidCommonState() {
        assertThrows(IllegalArgumentException.class,
                () -> new DailyReading(" ", 10.0, 50.0, 1010.0, 5.0, 10.0));
        assertThrows(IllegalArgumentException.class,
                () -> new StormReading("2026-10-05", 10.0, 120.0, 990.0, 20.0, 25.0));
    }

    @Test
    void enumLabelsAndPolymorphicCollectionWorkTogether() {
        List<WeatherReading> readings = List.of(
                new DailyReading("2026-10-06", 14.0, 50.0, 1013.0, 5.0, 20.0),
                new StormReading("2026-10-07", 8.0, 90.0, 980.0, 22.0, 30.0)
        );

        assertEquals("щоденний", readings.get(0).getKind().label());
        assertEquals("штормовий", readings.get(1).getKind().label());
        assertEquals(2, readings.size());
    }
}