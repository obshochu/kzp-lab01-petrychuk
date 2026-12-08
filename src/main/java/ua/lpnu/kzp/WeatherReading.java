package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Базовий запечатаний абстрактний клас метеорологічного спостереження.
 * Інкапсулює спільні поля, валідацію інваріантів, логічну рівність
 * та контракт поліморфного обчислення індексу небезпеки.
 */
public abstract sealed class WeatherReading permits DailyReading, StormReading {

    private static final double MIN_TEMP = -100.0;
    private static final double MAX_TEMP = 70.0;
    private static final double MIN_HUMIDITY = 0.0;
    private static final double MAX_HUMIDITY = 100.0;
    private static final double STORM_WIND_THRESHOLD = 15.0;

    private final String date;
    private final double temperature;
    private final double humidity;
    private final double pressure;
    private final double wind;
    private final WeatherKind kind;

    /**
     * Створює метеорологічний запис із перевіреними спільними полями.
     *
     * @param date        дата спостереження (не null і не порожня)
     * @param temperature температура повітря у °C в межах [-100.0; 70.0]
     * @param humidity    відносна вологість у % в межах [0.0; 100.0]
     * @param pressure    атмосферний тиск (&gt; 0.0)
     * @param wind        швидкість вітру у м/с (&gt;= 0.0)
     * @param kind        категорія спостереження (не null)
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
                Objects.requireNonNull(kind, "Категорія спостереження не може бути null"),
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
            throw new IllegalArgumentException("дата не може бути порожньою");
        }
        return date.trim();
    }

    private static double validateTemperature(double temperature) {
        if (!Double.isFinite(temperature) || temperature < MIN_TEMP || temperature > MAX_TEMP) {
            throw new IllegalArgumentException("некоректна температура (має бути від -100 до 70)");
        }
        return temperature;
    }

    private static double validateHumidity(double humidity) {
        if (!Double.isFinite(humidity) || humidity < MIN_HUMIDITY || humidity > MAX_HUMIDITY) {
            throw new IllegalArgumentException("некоректна вологість (має бути від 0 до 100)");
        }
        return humidity;
    }

    private static double validatePressure(double pressure) {
        if (!Double.isFinite(pressure) || pressure <= 0.0) {
            throw new IllegalArgumentException("тиск має бути додатним");
        }
        return pressure;
    }

    private static double validateWind(double wind) {
        if (!Double.isFinite(wind) || wind < 0.0) {
            throw new IllegalArgumentException("швидкість вітру не може бути від'ємною");
        }
        return wind;
    }

    /**
     * Створює екземпляр відповідного підтипу {@link WeatherReading} із CSV-рядка.
     *
     * @param line рядок CSV із роздільником ';'
     * @return створений об'єкт {@link DailyReading} або {@link StormReading}
     */
    public static WeatherReading fromCsv(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 5 && parts.length != 6) {
            throw new IllegalArgumentException("очікується 5 полів, отримано " + parts.length);
        }

        String date = parts[0].trim();
        double temperature;
        double humidity;
        double pressure;
        double wind;
        try {
            temperature = Double.parseDouble(parts[1].trim());
            humidity = Double.parseDouble(parts[2].trim());
            pressure = Double.parseDouble(parts[3].trim());
            wind = Double.parseDouble(parts[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("числове поле має помилковий формат", e);
        }

        if (parts.length == 6) {
            String rawKind = parts[5].trim().toUpperCase(Locale.ROOT);
            if ("STORM".equals(rawKind)) {
                return new StormReading(date, temperature, humidity, pressure, wind, Math.max(wind, wind * 1.3));
            }
            if ("DAILY".equals(rawKind)) {
                return new DailyReading(date, temperature, humidity, pressure, wind, 25.0);
            }
            throw new IllegalArgumentException("невідома категорія спостереження: " + parts[5]);
        }

        if (wind >= STORM_WIND_THRESHOLD) {
            return new StormReading(date, temperature, humidity, pressure, wind, wind * 1.3);
        }
        return new DailyReading(date, temperature, humidity, pressure, wind, 20.0);
    }

    /**
     * Поліморфний метод обчислення індексу метеорологічної небезпеки.
     *
     * @return числовий індекс небезпеки для конкретного типу спостереження
     */
    public abstract double dangerIndex();

    public final String getDate() {
        return date;
    }

    public final double getTemperature() {
        return temperature;
    }

    public final double getHumidity() {
        return humidity;
    }

    public final double getPressure() {
        return pressure;
    }

    public final double getWind() {
        return wind;
    }

    public final WeatherKind getKind() {
        return kind;
    }

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        WeatherReading that = (WeatherReading) other;
        return date.equals(that.date) && kind == that.kind;
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), date, kind);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s [%s]: T=%.2f°C, H=%.2f%%, P=%.2f, W=%.2f м/с, індекс=%.2f",
                date, kind.label(), temperature, humidity, pressure, wind, dangerIndex()
        );
    }
}