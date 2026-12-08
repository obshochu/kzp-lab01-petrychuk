package ua.lpnu.kzp;

import java.io.IOException;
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
     * Розбирає рядки CSV у список об'єктів {@link WeatherReading} та формує звіт
     * за допомогою потокових запитів {@link WeatherReport}.
     *
     * @param lines список рядків з вхідного CSV-файла
     * @return відформатований текст звіту
     */
    public static String processWeatherRecords(List<String> lines) {
        List<WeatherReading> readings = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            int lineNumber = index + 1;
            try {
                readings.add(WeatherReading.fromCsv(line));
            } catch (IllegalArgumentException e) {
                errors.add("Рядок %d: %s".formatted(lineNumber, e.getMessage()));
            }
        }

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
        return sb.toString();
    }
}