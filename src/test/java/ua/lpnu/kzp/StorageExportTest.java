package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Модульні тести параметризованого сховища, анотації {@link CsvColumn},
 * рефлексивного {@link CsvExporter}, {@link CsvParser} та round-trip (Варіант 18).
 */
class StorageExportTest {

    @TempDir
    Path tempDir;

    private static final class CustomNote {
        @CsvColumn("Мітка")
        private final String label;

        @CsvColumn("Коментар")
        private final String note;

        private CustomNote(String label, String note) {
            this.label = label;
            this.note = note;
        }
    }

    private static final class UnannotatedDto {
        private final String plain = "value";
    }

    @Test
    void repositoryStoresItemsReturnsUnmodifiableSnapshotAndFindsByPredicate() {
        Repository<WeatherReadingRecord> repository = new Repository<>();
        WeatherReadingRecord r1 = new WeatherReadingRecord("2026-09-01", 18.5, 62.0, 1014.0, 4.2);
        WeatherReadingRecord r2 = new WeatherReadingRecord("2026-09-02", -2.4, 78.0, 1021.0, 11.8);

        repository.add(r1);
        repository.add(r2);

        List<WeatherReadingRecord> snapshot = repository.all();
        assertEquals(2, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(r1));

        List<WeatherReadingRecord> windy = repository.find(rec -> rec.getWind() > 10.0);
        assertEquals(List.of(r2), windy);
    }

    @Test
    void exportsAndRestoresFiveWeatherRecordsRoundTripWithDeterministicHeader() throws Exception {
        List<WeatherReadingRecord> original = List.of(
                new WeatherReadingRecord("2026-09-01", 18.5, 62.0, 1014.0, 4.2),
                new WeatherReadingRecord("2026-09-02", -2.4, 78.0, 1021.0, 11.8),
                new WeatherReadingRecord("2026-09-03", 24.0, 58.0, 1009.0, 3.1),
                new WeatherReadingRecord("2026-09-04", 15.2, 70.0, 1012.5, 6.4),
                new WeatherReadingRecord("2026-09-05, Львів (станція \"Північ\")", 19.0, 64.0, 1016.0, 5.0)
        );

        Path csvPath = tempDir.resolve("weather-roundtrip.csv");
        CsvExporter.write(csvPath, WeatherReadingRecord.class, original);

        String csvText = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csvText);

        assertEquals(6, rows.size());
        assertEquals("дата,вологість,тиск,температура,вітер", String.join(",", rows.get(0)));
        assertTrue(csvText.contains("\"2026-09-05, Львів (станція \"\"Північ\"\")\""));

        List<WeatherReadingRecord> restored = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            restored.add(WeatherReadingRecord.fromFields(rows.get(i)));
        }
        assertEquals(original, restored);
    }

    @Test
    void exporterWorksWithAnyAnnotatedClassAndPreservesMultilineFields() throws Exception {
        List<CustomNote> notes = List.of(
                new CustomNote("N-1", "Перший рядок,\nДругий \"рядок\"")
        );
        Path csvPath = tempDir.resolve("notes.csv");
        CsvExporter.write(csvPath, CustomNote.class, notes);

        String csvText = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csvText);

        assertEquals(2, rows.size());
        assertEquals(List.of("Мітка", "Коментар"), rows.get(0));
        assertEquals(List.of("N-1", "Перший рядок,\nДругий \"рядок\""), rows.get(1));
    }

    @Test
    void handlesEmptyExportAndRejectsInvalidCsvAndUnannotatedClass() throws Exception {
        Path emptyCsvPath = tempDir.resolve("empty.csv");
        CsvExporter.write(emptyCsvPath, WeatherReadingRecord.class, List.of());

        String emptyContent = Files.readString(emptyCsvPath, StandardCharsets.UTF_8);
        List<List<String>> headerOnly = CsvParser.parseDocument(emptyContent);
        assertEquals(List.of(List.of("дата", "вологість", "тиск", "температура", "вітер")), headerOnly);

        DataStorageException wrongFieldsEx = assertThrows(
                DataStorageException.class,
                () -> WeatherReadingRecord.fromCsv("2026-09-01,62.0,1014.0")
        );
        assertTrue(wrongFieldsEx.getMessage().contains("5 полів"));

        DataStorageException badNumberEx = assertThrows(
                DataStorageException.class,
                () -> WeatherReadingRecord.fromCsv("2026-09-01,not_a_number,1014.0,18.5,4.2")
        );
        assertTrue(badNumberEx.getCause() instanceof NumberFormatException);

        assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(tempDir.resolve("none.csv"), UnannotatedDto.class, List.of())
        );
    }

    @Test
    void wrapsFileIoExceptionIntoDataStorageExceptionWithCause() throws Exception {
        Path directoryInsteadOfFile = tempDir.resolve("sub-dir");
        Files.createDirectories(directoryInsteadOfFile);

        DataStorageException exception = assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(directoryInsteadOfFile, WeatherReadingRecord.class, List.of())
        );
        assertTrue(exception.getCause() instanceof IOException);
    }
}