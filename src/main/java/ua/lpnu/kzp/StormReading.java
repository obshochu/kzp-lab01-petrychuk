package ua.lpnu.kzp;

/**
 * Штормове метеорологічне спостереження з поривами вітру.
 */
public final class StormReading extends WeatherReading {

    private final double gustSpeed;

    /**
     * Створює запис штормового спостереження.
     *
     * @param date        дата вимірювання
     * @param temperature температура повітря в °C
     * @param humidity    вологість у %
     * @param pressure    атмосферний тиск у гПа
     * @param wind        середня швидкість вітру в м/с
     * @param gustSpeed   максимальні пориви вітру в м/с (>= wind)
     */
    public StormReading(
            String date,
            double temperature,
            double humidity,
            double pressure,
            double wind,
            double gustSpeed) {
        super(date, temperature, humidity, pressure, wind, WeatherKind.STORM);
        if (!Double.isFinite(gustSpeed) || gustSpeed < wind) {
            throw new IllegalArgumentException("швидкість поривів вітру не може бути меншою за швидкість вітру");
        }
        this.gustSpeed = gustSpeed;
    }

    /** Повертає швидкість поривів вітру в м/с. */
    public double getGustSpeed() {
        return gustSpeed;
    }

    @Override
    public double dangerIndex() {
        double pressureDrop = Math.max(0.0, 1013.0 - getPressure());
        return gustSpeed * 1.1 + pressureDrop * 0.15;
    }
}