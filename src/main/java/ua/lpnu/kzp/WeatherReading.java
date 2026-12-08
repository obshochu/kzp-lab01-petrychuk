package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Описує незмінний запис показників метеостанції (Варіант 18).
 */
public final class WeatherReading {

    private final String date;
    private final double temperature;
    private final double humidity;
    private final double pressure;
    private final double wind;

    /**
     * Створює коректний запис показників метеостанції після перевірки інваріантів.
     *
     * @param date        дата вимірювання (не null і не порожня)
     * @param temperature температура повітря в °C
     * @param humidity    відносна вологість повітря у межах [0; 100] %
     * @param pressure    атмосферний тиск (> 0)
     * @param wind        швидкість вітру (>= 0) в м/с
     */
    public WeatherReading(String date, double temperature, double humidity, double pressure, double wind) {
        Objects.requireNonNull(date, "дата не може бути null");
        if (date.isBlank()) {
            throw new IllegalArgumentException("порожнє поле дати");
        }
        if (!Double.isFinite(temperature) || temperature < -100.0 || temperature > 70.0) {
            throw new IllegalArgumentException("температура поза фізично допустимим діапазоном");
        }
        if (!Double.isFinite(humidity) || humidity < 0.0 || humidity > 100.0) {
            throw new IllegalArgumentException("некоректна вологість (має бути від 0 до 100)");
        }
        if (!Double.isFinite(pressure) || pressure <= 0.0 || !Double.isFinite(wind) || wind < 0.0) {
            throw new IllegalArgumentException("від'ємний або нульовий тиск чи від'ємна швидкість вітру");
        }

        this.date = date.trim();
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        this.wind = wind;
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

            return new WeatherReading(date, temperature, humidity, pressure, wind);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("числове поле має помилковий формат", e);
        }
    }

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

    /**
     * Повертає форматоване текстове подання запису метеостанції.
     *
     * @return рядок із показниками погоди
     */
    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "%s: %.2f °C, вологість %.2f %%, тиск %.2f, вітер %.2f м/с",
                date, temperature, humidity, pressure, wind);
    }
}