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
     * Перевіряє записи метеостанції та обчислює чотири показники варіанта.
     *
     * @param lines список рядків з вхідного CSV-файла
     * @return відформатований текст звіту
     */
    public static String processWeatherRecords(List<String> lines) {
        List<String> errors = new ArrayList<>();
        int validCount = 0;
        double minTemperature = Double.POSITIVE_INFINITY;
        double totalHumidity = 0.0;
        double maxWind = Double.NEGATIVE_INFINITY;

        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            int lineNumber = index + 1;

            if (line == null || line.isBlank()) {
                errors.add("Рядок %d: порожній рядок".formatted(lineNumber));
                continue;
            }

            String[] fields = line.split(";", -1);
            if (fields.length != 5) {
                errors.add("Рядок %d: очікується 5 полів, отримано %d".formatted(lineNumber, fields.length));
                continue;
            }

            String date = fields[0].trim();
            if (date.isBlank()) {
                errors.add("Рядок %d: порожнє поле дати".formatted(lineNumber));
                continue;
            }

            try {
                double temperature = Double.parseDouble(fields[1].trim());
                double humidity = Double.parseDouble(fields[2].trim());
                double pressure = Double.parseDouble(fields[3].trim());
                double wind = Double.parseDouble(fields[4].trim());

                if (humidity < 0 || humidity > 100) {
                    errors.add("Рядок %d: некоректна вологість (має бути від 0 до 100)".formatted(lineNumber));
                    continue;
                }
                if (pressure <= 0 || wind < 0) {
                    errors.add("Рядок %d: від'ємний або нульовий тиск чи від'ємна швидкість вітру".formatted(lineNumber));
                    continue;
                }

                validCount++;
                minTemperature = Math.min(minTemperature, temperature);
                totalHumidity += humidity;
                maxWind = Math.max(maxWind, wind);

            } catch (NumberFormatException e) {
                errors.add("Рядок %d: числове поле має помилковий формат".formatted(lineNumber));
            }
        }

        double avgHumidity = validCount == 0 ? 0.0 : totalHumidity / validCount;
        double displayMinTemp = validCount == 0 ? 0.0 : minTemperature;
        double displayMaxWind = validCount == 0 ? 0.0 : maxWind;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "Коректних записів: %d%n", validCount));
        sb.append(String.format(Locale.ROOT, "Мінімальна температура: %.2f °C%n", displayMinTemp));
        sb.append(String.format(Locale.ROOT, "Середня вологість: %.2f %%%n", avgHumidity));
        sb.append(String.format(Locale.ROOT, "Найбільша швидкість вітру: %.2f м/с%n", displayMaxWind));
        sb.append(String.format(Locale.ROOT, "Помилок: %d%n", errors.size()));
        for (String err : errors) {
            sb.append(String.format(Locale.ROOT, "%s%n", err));
        }
        return sb.toString();
    }
}
