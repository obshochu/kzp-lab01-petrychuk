package ua.lpnu.kzp;

/**
 * Незмінне допоміжне значення для зберігання показників температури та вологості.
 *
 * @param minTemperature мінімальна температура (°C)
 * @param averageHumidity середня відносна вологість (%)
 */
public record TemperatureHumidity(double minTemperature, double averageHumidity) {

    /**
     * Перевіряє коректність значень температури та вологості.
     */
    public TemperatureHumidity {
        if (!Double.isFinite(minTemperature) || !Double.isFinite(averageHumidity)) {
            throw new IllegalArgumentException("Показники мають бути скінченними числами");
        }
        if (averageHumidity < 0.0 || averageHumidity > 100.0) {
            throw new IllegalArgumentException("Вологість має бути у межах від 0 до 100 %");
        }
    }
}