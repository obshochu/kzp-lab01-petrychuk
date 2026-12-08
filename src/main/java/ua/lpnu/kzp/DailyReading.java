package ua.lpnu.kzp;

/**
 * Щоденне (штатне) метеорологічне спостереження.
 */
public final class DailyReading extends WeatherReading {

    private final double cloudCover;

    /**
     * Створює запис щоденного спостереження.
     *
     * @param date        дата вимірювання
     * @param temperature температура повітря в °C
     * @param humidity    вологість у %
     * @param pressure    атмосферний тиск у гПа
     * @param wind        швидкість вітру в м/с
     * @param cloudCover  хмарність у межах [0; 100] %
     */
    public DailyReading(
            String date,
            double temperature,
            double humidity,
            double pressure,
            double wind,
            double cloudCover) {
        super(date, temperature, humidity, pressure, wind, WeatherKind.DAILY);
        if (!Double.isFinite(cloudCover) || cloudCover < 0.0 || cloudCover > 100.0) {
            throw new IllegalArgumentException("хмарність має бути в межах від 0 до 100");
        }
        this.cloudCover = cloudCover;
    }

    /** Повертає відносну хмарність у %. */
    public double getCloudCover() {
        return cloudCover;
    }

    @Override
    public double dangerIndex() {
        return getWind() * 1.2 + getHumidity() * 0.05 + cloudCover * 0.03;
    }
}