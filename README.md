# Кросплатформні засоби програмування — Варіант 18 (Метеостанція)

Консольний Java-застосунок для розбору, валідації, поліморфного аналізу та потокової обробки (Stream API) метеорологічних спостережень із CSV-файлу.

## Структура моделі та потокових запитів (Лабораторна робота № 4)

- `WeatherKind` — перелічуваний тип категорій спостережень (`DAILY` — «щоденний», `STORM` — «штормовий»).
- `WeatherReading` — базовий `abstract sealed` клас з перевіркою інваріантів, фабричним методом `fromCsv(String)`, узгодженими `equals`/`hashCode` та поліморфним методом `dangerIndex()`.
- `DailyReading` / `StormReading` — конкретні `final` підтипи метеоспостережень із власними формулами індексу небезпеки.
- `WeatherReport` — утилітний клас чистих потокових запитів (`Stream API`):
  - `filterByWindAbove` (`filter` за порогом швидкості вітру);
  - `extractDates` (`map` у список дат);
  - `averageTemperatureByMonth` (`Collectors.groupingBy` із `TreeMap` та `averagingDouble`);
  - `temperatureStatistics` (`Collectors.summarizingDouble`);
  - `topByTemperature` (складений компаратор `temperature` за спаданням, `date` за зростанням + `limit`);
  - `findByDate` (безпечний пошук із поверненням `Optional<WeatherReading>`).
- `Main` — точка входу, що формує контрольний звіт за допомогою `WeatherReport` без циклових накопичень.

## Збірка, перевірка та запуск

```powershell
.\mvnw.cmd clean verify package
java -jar target\lab01-1.0.0.jar