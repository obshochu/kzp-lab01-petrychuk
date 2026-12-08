package ua.lpnu.kzp;

/**
 * Штормове метеорологічне спостереження з урахуванням поривів вітру.
 */
public final class StormReading extends WeatherReading {

    private final double gustSpeed;

    /**
     * Створює штормове спостереження із заданою швидкістю поривів вітру.
     *
     * @param date        дата спостереження
     * @param temperature температура повітря у °C
     * @param humidity    відносна вологість у %
     * @param pressure    атмосферний тиск
     * @param wind        середня швидкість вітру у м/с
     * @param gustSpeed   максимальні пориви вітру у м/с (не менші за {@code wind})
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
            throw new IllegalArgumentException("пориви вітру не можуть бути меншими за швидкість вітру");
        }
        this.gustSpeed = gustSpeed;
    }

    /**
     * Повертає максимальну швидкість поривів вітру.
     *
     * @return швидкість поривів у м/с
     */
    public double getGustSpeed() {
        return gustSpeed;
    }

    /**
     * Обчислює підвищений індекс метеорологічної небезпеки для шторму
     * з урахуванням поривів вітру та низького атмосферного тиску.
     */
    @Override
    public double dangerIndex() {
        double pressureDrop = Math.max(0.0, 1013.0 - getPressure());
        return getWind() * 2.0 + gustSpeed * 1.5 + pressureDrop * 0.2;
    }
}