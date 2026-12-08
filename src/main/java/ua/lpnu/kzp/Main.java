package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Головний клас консольної програми для обробки метеоданих (Варіант 18).
 */
public final class Main {

    private Main() {
    }

    /**
     * Точка входу до програми. Підтримує аргументи --help, --version, --input та --output.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        if (args.length == 1 && "--version".equals(args[0])) {
            System.out.printf("%s%n", BuildInfo.version());
            return;
        }
        if (args.length == 1 && "--help".equals(args[0])) {
            System.out.printf("Використання: java -jar lab01-1.0.0.jar [--help] [--version] [--input <файл>] [--output <файл>]%n");
            return;
        }

        Path inputPath = Path.of("data", "input.csv");
        Path outputPath = Path.of("out", "report.txt");

        for (int i = 0; i < args.length; i++) {
            if ("--input".equals(args[i]) && i + 1 < args.length) {
                inputPath = Path.of(args[++i]);
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                outputPath = Path.of(args[++i]);
            } else {
                System.err.printf("Невідомий або неповний аргумент: %s%n", args[i]);
                return;
            }
        }

        try {
            List<String> lines = FileReport.readLines(inputPath);
            String report = processWeatherRecords(lines);
            System.out.print(report);
            FileReport.writeReport(outputPath, report);
        } catch (IOException e) {
            System.err.printf("Помилка роботи з файлами: %s%n", e.getMessage());
        }
    }

    /**
     * Розбирає рядки CSV, зберігає записи у {@link Repository}, формує контрольний звіт
     * та виконує рефлексивний експорт у CSV із перевіркою round-trip.
     *
     * @param lines список рядків з вхідного CSV-файла
     * @return відформатований текст звіту
     */
    public static String processWeatherRecords(List<String> lines) {
        Repository<WeatherReading> readingRepository = new Repository<>();
        Repository<WeatherReadingRecord> exportRepository = new Repository<>();
        List<String> errors = new ArrayList<>();

        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            int lineNumber = index + 1;
            try {
                WeatherReading reading = WeatherReading.fromCsv(line);
                readingRepository.add(reading);
                exportRepository.add(WeatherReadingRecord.fromReading(reading));
            } catch (IllegalArgumentException e) {
                errors.add("Рядок %d: %s".formatted(lineNumber, e.getMessage()));
            }
        }

        List<WeatherReading> readings = readingRepository.all();
        DoubleSummaryStatistics tempStats = WeatherReport.temperatureStatistics(readings);
        DoubleSummaryStatistics humidityStats = WeatherReport.humidityStatistics(readings);

        int validCount = (int) tempStats.getCount();
        TemperatureHumidity tempHumidity = new TemperatureHumidity(
                validCount == 0 ? 0.0 : tempStats.getMin(),
                validCount == 0 ? 0.0 : humidityStats.getAverage()
        );
        double displayMaxWind = WeatherReport.maxWind(readings);

        List<WeatherReading> windyReadings = WeatherReport.filterByWindAbove(
                readings, WeatherReport.DEFAULT_WIND_THRESHOLD);
        List<String> dates = WeatherReport.extractDates(readings);
        Map<String, Double> avgTempByMonth = WeatherReport.averageTemperatureByMonth(readings);
        List<WeatherReading> topReadings = WeatherReport.topByTemperature(
                readings, WeatherReport.DEFAULT_TOP_LIMIT);

        String formattedMonthly = avgTempByMonth.entrySet().stream()
                .map(entry -> String.format(Locale.ROOT, "%s=%.2f", entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(", ", "{", "}"));

        String formattedTop = topReadings.stream()
                .map(r -> String.format(Locale.ROOT, "%s (%.2f °C)", r.getDate(), r.getTemperature()))
                .collect(Collectors.joining(", ", "[", "]"));

        boolean roundTripOk = false;
        Path csvExportPath = Path.of("out", "weather-records.csv");
        try {
            List<WeatherReadingRecord> originalRecords = exportRepository.all();
            CsvExporter.write(csvExportPath, WeatherReadingRecord.class, originalRecords);
            String exportedCsv = Files.readString(csvExportPath, StandardCharsets.UTF_8);
            List<List<String>> rows = CsvParser.parseDocument(exportedCsv);
            List<WeatherReadingRecord> restoredRecords = new ArrayList<>();
            for (int i = 1; i < rows.size(); i++) {
                restoredRecords.add(WeatherReadingRecord.fromFields(rows.get(i)));
            }
            roundTripOk = originalRecords.equals(restoredRecords);
        } catch (DataStorageException | IOException e) {
            errors.add("Помилка CSV-експорту: " + e.getMessage());
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "Коректних записів: %d%n", validCount));
        sb.append(String.format(Locale.ROOT, "Мінімальна температура: %.2f °C%n", tempHumidity.minTemperature()));
        sb.append(String.format(Locale.ROOT, "Середня вологість: %.2f %%%n", tempHumidity.averageHumidity()));
        sb.append(String.format(Locale.ROOT, "Найбільша швидкість вітру: %.2f м/с%n", displayMaxWind));
        sb.append(String.format(Locale.ROOT, "Помилок: %d%n", errors.size()));
        for (String err : errors) {
            sb.append(String.format(Locale.ROOT, "%s%n", err));
        }
        sb.append(String.format(Locale.ROOT, "Унікальних записів: %d%n", WeatherReport.countUnique(readings)));
        sb.append(String.format(Locale.ROOT, "Максимальний індекс небезпеки: %.2f%n", WeatherReport.maxDangerIndex(readings)));
        sb.append(String.format(Locale.ROOT, "Записів із вітром > %.1f м/с: %d%n",
                WeatherReport.DEFAULT_WIND_THRESHOLD, windyReadings.size()));
        sb.append(String.format(Locale.ROOT, "Дати спостережень: %s%n", dates));
        sb.append(String.format(Locale.ROOT, "Середня температура за місяцями: %s%n", formattedMonthly));
        sb.append(String.format(Locale.ROOT, "Топ-%d за температурою: %s%n",
                WeatherReport.DEFAULT_TOP_LIMIT, formattedTop));
        sb.append(String.format(Locale.ROOT, "CSV-експорт (UTF-8) round-trip: %s%n", roundTripOk));
        return sb.toString();
    }
}