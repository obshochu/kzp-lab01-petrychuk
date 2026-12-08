package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Абстрактний базовий тип метеорологічного спостереження (Варіант 18).
 */
public abstract sealed class WeatherReading permits DailyReading, StormReading {

    private final String date;
    private final double temperature;
    private final double humidity;
    private final double pressure;
    private final double wind;
    private final WeatherKind kind;

    /**
     * Ініціалізує та перевіряє спільні інваріанти метеорологічного запису.
     *
     * @param date        дата вимірювання (не null і не порожня)
     * @param temperature температура повітря в °C
     * @param humidity    відносна вологість повітря у межах [0; 100] %
     * @param pressure    атмосферний тиск (> 0)
     * @param wind        швидкість вітру (>= 0) в м/с
     * @param kind        категорія спостереження
     */
    protected WeatherReading(
            String date,
            double temperature,
            double humidity,
            double pressure,
            double wind,
            WeatherKind kind) {
        this(
                validateDate(date),
                validateTemperature(temperature),
                validateHumidity(humidity),
                validatePressure(pressure),
                validateWind(wind),
                Objects.requireNonNull(kind, "категорія спостереження не може бути null"),
                true
        );
    }

    private WeatherReading(
            String date,
            double temperature,
            double humidity,
            double pressure,
            double wind,
            WeatherKind kind,
            boolean validated) {
        this.date = date;
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        this.wind = wind;
        this.kind = kind;
    }

    private static String validateDate(String date) {
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("порожнє поле дати");
        }
        return date.trim();
    }

    private static double validateTemperature(double temperature) {
        if (!Double.isFinite(temperature) || temperature < -100.0 || temperature > 70.0) {
            throw new IllegalArgumentException("температура поза фізично допустимим діапазоном");
        }
        return temperature;
    }

    private static double validateHumidity(double humidity) {
        if (!Double.isFinite(humidity) || humidity < 0.0 || humidity > 100.0) {
            throw new IllegalArgumentException("некоректна вологість (має бути від 0 до 100)");
        }
        return humidity;
    }

    private static double validatePressure(double pressure) {
        if (!Double.isFinite(pressure) || pressure <= 0.0) {
            throw new IllegalArgumentException("від'ємний або нульовий тиск");
        }
        return pressure;
    }

    private static double validateWind(double wind) {
        if (!Double.isFinite(wind) || wind < 0.0) {
            throw new IllegalArgumentException("від'ємна швидкість вітру");
        }
        return wind;
    }

    /**
     * Створює об'єкт запису метеостанції з CSV-рядка.
     *
     * @param line рядок формату date;temperature;humidity;pressure;wind
     * @return створений об'єкт {@link WeatherReading}
     * @throws IllegalArgumentException якщо рядок має некоректну структуру або неприпустимі значення
     */
    public static WeatherReading fromCsv(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }

        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("очікується 5 полів, отримано " + fields.length);
        }

        String date = fields[0].trim();
        if (date.isBlank()) {
            throw new IllegalArgumentException("порожнє поле дати");
        }

        try {
            double temperature = Double.parseDouble(fields[1].trim());
            double humidity = Double.parseDouble(fields[2].trim());
            double pressure = Double.parseDouble(fields[3].trim());
            double wind = Double.parseDouble(fields[4].trim());

            if (wind >= 10.0) {
                return new StormReading(date, temperature, humidity, pressure, wind, wind * 1.35);
            }
            return new DailyReading(date, temperature, humidity, pressure, wind, 45.0);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("числове поле має помилковий формат", e);
        }
    }

    /** Обчислює поліморфний індекс метеорологічної небезпеки. */
    public abstract double dangerIndex();

    /** Повертає дату вимірювання. */
    public String getDate() {
        return date;
    }

    /** Повертає температуру повітря в °C. */
    public double getTemperature() {
        return temperature;
    }

    /** Повертає відносну вологість повітря у %. */
    public double getHumidity() {
        return humidity;
    }

    /** Повертає атмосферний тиск. */
    public double getPressure() {
        return pressure;
    }

    /** Повертає швидкість вітру в м/с. */
    public double getWind() {
        return wind;
    }

    /** Повертає категорію спостереження. */
    public WeatherKind getKind() {
        return kind;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        WeatherReading that = (WeatherReading) o;
        return Objects.equals(date, that.date) && kind == that.kind;
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), date, kind);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "[%s] %s: %.2f °C, вологість %.2f %%, тиск %.2f, вітер %.2f м/с",
                kind.label(), date, temperature, humidity, pressure, wind);
    }
}