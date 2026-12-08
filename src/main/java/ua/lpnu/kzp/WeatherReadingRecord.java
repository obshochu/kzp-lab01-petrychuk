package ua.lpnu.kzp;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Запис спостереження метеостанції для параметризованого сховища та рефлексивного CSV-експорту (Варіант 18).
 * Порядок стовпців визначається сортуванням імен полів: date, humidity, pressure, temperature, wind.
 */
public final class WeatherReadingRecord {

    @CsvColumn("дата")
    private final String date;

    @CsvColumn("температура")
    private final double temperature;

    @CsvColumn("вологість")
    private final double humidity;

    @CsvColumn("тиск")
    private final double pressure;

    @CsvColumn("вітер")
    private final double wind;

    /**
     * Створює перевірений запис спостереження метеостанції.
     *
     * @param date        дата або мітка спостереження (ключ round-trip)
     * @param temperature температура повітря в °C
     * @param humidity    відносна вологість у межах [0; 100] %
     * @param pressure    атмосферний тиск (> 0)
     * @param wind        швидкість вітру (>= 0) в м/с
     */
    public WeatherReadingRecord(
            String date,
            double temperature,
            double humidity,
            double pressure,
            double wind) {
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("Дата спостереження не може бути порожньою");
        }
        if (!Double.isFinite(temperature) || temperature < -100.0 || temperature > 70.0) {
            throw new IllegalArgumentException("Температура поза фізично допустимим діапазоном");
        }
        if (!Double.isFinite(humidity) || humidity < 0.0 || humidity > 100.0) {
            throw new IllegalArgumentException("Вологість має бути в межах від 0 до 100 %");
        }
        if (!Double.isFinite(pressure) || pressure <= 0.0) {
            throw new IllegalArgumentException("Атмосферний тиск має бути додатним");
        }
        if (!Double.isFinite(wind) || wind < 0.0) {
            throw new IllegalArgumentException("Швидкість вітру не може бути від'ємною");
        }

        this.date = date.trim();
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        this.wind = wind;
    }

    /**
     * Створює запис експорту з поліморфного об'єкта {@link WeatherReading}.
     *
     * @param reading поліморфне метеоспостереження
     * @return екземпляр {@link WeatherReadingRecord}
     */
    public static WeatherReadingRecord fromReading(WeatherReading reading) {
        Objects.requireNonNull(reading, "Об'єкт спостереження не може бути null");
        return new WeatherReadingRecord(
                reading.getDate(),
                reading.getTemperature(),
                reading.getHumidity(),
                reading.getPressure(),
                reading.getWind()
        );
    }

    /**
     * Відновлює запис із одного CSV-рядка у порядку експортованих полів
     * ({@code дата,вологість,тиск,температура,вітер}).
     *
     * @param line один CSV-рядок без заголовка
     * @return відновлений об'єкт {@link WeatherReadingRecord}
     * @throws DataStorageException якщо рядок пошкоджений або містить хибні значення
     */
    public static WeatherReadingRecord fromCsv(String line) throws DataStorageException {
        List<String> fields = CsvParser.parse(line);
        return fromFields(fields);
    }

    /**
     * Відновлює запис зі списку вже розібраних CSV-полів.
     *
     * @param fields список із 5 полів у порядку: date, humidity, pressure, temperature, wind
     * @return відновлений об'єкт {@link WeatherReadingRecord}
     * @throws DataStorageException якщо кількість або формат полів некоректні
     */
    public static WeatherReadingRecord fromFields(List<String> fields) throws DataStorageException {
        if (fields == null || fields.size() != 5) {
            throw new DataStorageException(
                    "Очікується 5 полів CSV, отримано: " + (fields == null ? 0 : fields.size()));
        }
        try {
            String parsedDate = fields.get(0);
            double parsedHumidity = Double.parseDouble(fields.get(1).trim());
            double parsedPressure = Double.parseDouble(fields.get(2).trim());
            double parsedTemperature = Double.parseDouble(fields.get(3).trim());
            double parsedWind = Double.parseDouble(fields.get(4).trim());
            return new WeatherReadingRecord(
                    parsedDate,
                    parsedTemperature,
                    parsedHumidity,
                    parsedPressure,
                    parsedWind
            );
        } catch (IllegalArgumentException e) {
            throw new DataStorageException("Некоректні дані рядка метеоспостереження", e);
        }
    }

    public String getDate() {
        return date;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public double getPressure() {
        return pressure;
    }

    public double getWind() {
        return wind;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WeatherReadingRecord that)) {
            return false;
        }
        return Double.compare(temperature, that.temperature) == 0
                && Double.compare(humidity, that.humidity) == 0
                && Double.compare(pressure, that.pressure) == 0
                && Double.compare(wind, that.wind) == 0
                && Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, temperature, humidity, pressure, wind);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "%s: %.2f °C, вологість %.2f %%, тиск %.2f, вітер %.2f м/с",
                date, temperature, humidity, pressure, wind);
    }
}