package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Тести перевірки версії та обробки метеоданих. */
class MainTest {

    @Test
    void versionContainsProjectVersionAndBuildNumber() {
        String version = BuildInfo.version();
        assertTrue(version.matches("\\d+\\.\\d+\\.\\d+\\+\\w+"),
                "Неочікуваний формат версії: %s".formatted(version));
    }

    @Test
    void validAndInvalidRecordsAreProcessedCorrectly() {
        List<String> sample = List.of(
                "2026-09-01;10.0;60.0;755.0;5.0",
                "2026-09-02;-5.0;80.0;760.0;12.5",
                "",
                "2026-09-03;текст;50.0;750.0;3.0",
                "2026-09-04;15.0;-5.0;750.0;3.0"
        );

        String report = Main.processWeatherRecords(sample);

        assertTrue(report.contains("Коректних записів: 2"));
        assertTrue(report.contains("Мінімальна температура: -5.00 °C"));
        assertTrue(report.contains("Середня вологість: 70.00 %"));
        assertTrue(report.contains("Найбільша швидкість вітру: 12.50 м/с"));
        assertTrue(report.contains("Помилок: 3"));
    }

    @Test
    void emptyInputProducesZeroMetrics() {
        String report = Main.processWeatherRecords(List.of());
        assertTrue(report.contains("Коректних записів: 0"));
        assertTrue(report.contains("Середня вологість: 0.00 %"));
    }
}