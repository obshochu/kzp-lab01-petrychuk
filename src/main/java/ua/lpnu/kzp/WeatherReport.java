package ua.lpnu.kzp;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Набір чистих потокових запитів (Stream API) для аналізу метеорологічних даних (Варіант 18).
 */
public final class WeatherReport {

    /** Поріг швидкості вітру за замовчуванням для відбору сильного вітру (м/с). */
    public static final double DEFAULT_WIND_THRESHOLD = 10.0;

    /** Кількість записів за замовчуванням у рейтингу top-N. */
    public static final int DEFAULT_TOP_LIMIT = 5;

    /** Компаратор: температура за спаданням, за рівності — дата за зростанням. */
    public static final Comparator<WeatherReading> BY_TEMPERATURE_DESC_THEN_DATE =
            Comparator.comparingDouble(WeatherReading::getTemperature)
                    .reversed()
                    .thenComparing(WeatherReading::getDate);

    private WeatherReport() {
    }

    /**
     * 1. Відбирає записи, у яких швидкість вітру строго перевищує заданий поріг.
     *
     * @param readings  колекція метеоспостережень
     * @param threshold порогове значення швидкості вітру (м/с)
     * @return незмінний список відібраних записів
     */
    public static List<WeatherReading> filterByWindAbove(
            List<WeatherReading> readings, double threshold) {
        if (!Double.isFinite(threshold)) {
            throw new IllegalArgumentException("Поріг вітру має бути скінченним числом");
        }
        return streamOf(readings)
                .filter(reading -> reading.getWind() > threshold)
                .toList();
    }

    /**
     * 2. Перетворює список спостережень на список дат вимірювань.
     *
     * @param readings колекція метеоспостережень
     * @return незмінний список дат
     */
    public static List<String> extractDates(List<WeatherReading> readings) {
        return streamOf(readings)
                .map(WeatherReading::getDate)
                .toList();
    }

    /**
     * 3. Групує записи за місяцем (формат YYYY-MM) та обчислює середню температуру в кожному місяці.
     *
     * @param readings колекція метеоспостережень
     * @return впорядкована за місяцями мапа (місяць -> середня температура)
     */
    public static Map<String, Double> averageTemperatureByMonth(List<WeatherReading> readings) {
        return streamOf(readings)
                .collect(Collectors.groupingBy(
                        WeatherReport::extractMonthKey,
                        TreeMap::new,
                        Collectors.averagingDouble(WeatherReading::getTemperature)));
    }

    /**
     * 4. Обчислює зведену статистику (кількість, мінімум, максимум, суму, середнє) за температурою.
     *
     * @param readings колекція метеоспостережень
     * @return об'єкт статистики {@link DoubleSummaryStatistics}
     */
    public static DoubleSummaryStatistics temperatureStatistics(List<WeatherReading> readings) {
        return streamOf(readings)
                .collect(Collectors.summarizingDouble(WeatherReading::getTemperature));
    }

    /**
     * 5. Повертає перші {@code limit} спостережень з найвищою температурою
     * (за рівної температури — з ранішою датою).
     *
     * @param readings колекція метеоспостережень
     * @param limit    максимальна кількість елементів у результаті (не від'ємна)
     * @return незмінний список top-N записів
     */
    public static List<WeatherReading> topByTemperature(List<WeatherReading> readings, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт top-N не може бути від'ємним");
        }
        return streamOf(readings)
                .sorted(BY_TEMPERATURE_DESC_THEN_DATE)
                .limit(limit)
                .toList();
    }

    /**
     * 6. Шукає перше спостереження за вказаною датою.
     *
     * @param readings колекція метеоспостережень
     * @param date     шукана дата у форматі YYYY-MM-DD
     * @return {@link Optional} зі знайденим записом або {@link Optional#empty()}
     */
    public static Optional<WeatherReading> findByDate(List<WeatherReading> readings, String date) {
        Objects.requireNonNull(date, "Дата пошуку не може бути null");
        return streamOf(readings)
                .filter(reading -> reading.getDate().equals(date))
                .findFirst();
    }

    /**
     * Повертає зведену статистику вологості для збереження зворотного звіту.
     *
     * @param readings колекція метеоспостережень
     * @return статистика вологості
     */
    public static DoubleSummaryStatistics humidityStatistics(List<WeatherReading> readings) {
        return streamOf(readings)
                .collect(Collectors.summarizingDouble(WeatherReading::getHumidity));
    }

    /**
     * Повертає максимальну швидкість вітру або 0.0 для порожнього списку.
     *
     * @param readings колекція метеоспостережень
     * @return максимальна швидкість вітру (м/с)
     */
    public static double maxWind(List<WeatherReading> readings) {
        return streamOf(readings)
                .mapToDouble(WeatherReading::getWind)
                .max()
                .orElse(0.0);
    }

    /**
     * Повертає максимальний поліморфний індекс небезпеки або 0.0 для порожнього списку.
     *
     * @param readings колекція метеоспостережень
     * @return максимальний індекс небезпеки
     */
    public static double maxDangerIndex(List<WeatherReading> readings) {
        return streamOf(readings)
                .mapToDouble(WeatherReading::dangerIndex)
                .max()
                .orElse(0.0);
    }

    /**
     * Повертає кількість унікальних записів за {@code equals}/{@code hashCode}.
     *
     * @param readings колекція метеоспостережень
     * @return кількість унікальних записів
     */
    public static long countUnique(List<WeatherReading> readings) {
        return streamOf(readings)
                .distinct()
                .count();
    }

    private static String extractMonthKey(WeatherReading reading) {
        String date = reading.getDate();
        return date.length() >= 7 ? date.substring(0, 7) : date;
    }

    private static Stream<WeatherReading> streamOf(List<WeatherReading> readings) {
        return Objects.requireNonNull(readings, "Список записів не може бути null").stream();
    }
}