package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
     * Розбирає рядки CSV у список об'єктів {@link WeatherReading} та формує звіт.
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

        double minTemperature = Double.POSITIVE_INFINITY;
        double totalHumidity = 0.0;
        double maxWind = Double.NEGATIVE_INFINITY;

        for (WeatherReading reading : readings) {
            minTemperature = Math.min(minTemperature, reading.getTemperature());
            totalHumidity += reading.getHumidity();
            maxWind = Math.max(maxWind, reading.getWind());
        }

        int validCount = readings.size();
        TemperatureHumidity tempHumidity = new TemperatureHumidity(
                validCount == 0 ? 0.0 : minTemperature,
                validCount == 0 ? 0.0 : totalHumidity / validCount
        );
        double displayMaxWind = validCount == 0 ? 0.0 : maxWind;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "Коректних записів: %d%n", validCount));
        sb.append(String.format(Locale.ROOT, "Мінімальна температура: %.2f °C%n", tempHumidity.minTemperature()));
        sb.append(String.format(Locale.ROOT, "Середня вологість: %.2f %%%n", tempHumidity.averageHumidity()));
        sb.append(String.format(Locale.ROOT, "Найбільша швидкість вітру: %.2f м/с%n", displayMaxWind));
        sb.append(String.format(Locale.ROOT, "Помилок: %d%n", errors.size()));
        for (String err : errors) {
            sb.append(String.format(Locale.ROOT, "%s%n", err));
        }
        return sb.toString();
    }
}