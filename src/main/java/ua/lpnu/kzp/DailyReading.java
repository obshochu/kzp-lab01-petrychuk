package ua.lpnu.kzp;

/**
 * Щоденне (штатне) метеорологічне спостереження з урахуванням хмарності.
 */
public final class DailyReading extends WeatherReading {

    private final double cloudCover;

    /**
     * Створює щоденне спостереження із заданою хмарністю.
     *
     * @param date        дата спостереження
     * @param temperature температура повітря у °C
     * @param humidity    відносна вологість у %
     * @param pressure    атмосферний тиск
     * @param wind        швидкість вітру у м/с
     * @param cloudCover  хмарність у % в межах [0.0; 100.0]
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
            throw new IllegalArgumentException("хмарність має бути в межах від 0 до 100 %");
        }
        this.cloudCover = cloudCover;
    }

    /**
     * Повертає хмарність у відсотках.
     *
     * @return значення хмарності від 0 до 100 %
     */
    public double getCloudCover() {
        return cloudCover;
    }

    /**
     * Обчислює базовий індекс метеорологічної небезпеки для штатного дня
     * з урахуванням швидкості вітру, вологості та хмарності.
     */
    @Override
    public double dangerIndex() {
        return getWind() * 1.2 + (getHumidity() * 0.05) + (cloudCover * 0.03);
    }
}