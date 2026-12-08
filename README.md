# Кросплатформні засоби програмування — Варіант 18 (Метеостанція)

Консольний Java-застосунок для розбору, валідації, поліморфного аналізу, потокової обробки (`Stream API`), параметризованого зберігання (`Repository<T>`) та рефлексивного CSV-експорту метеорологічних спостережень у `UTF-8`.

## Архітектура та нові компоненти (Лабораторна робота № 5)

- `Repository<T>` — типобезпечне параметризоване сховище без raw types (`add`, `all`, `find(Predicate<? super T>)`).
- `DataStorageException` — власний checked-виняток предметної області із конструкторами `(String message)` та `(String message, Throwable cause)`.
- `@CsvColumn` — анотація часу виконання (`@Retention(RUNTIME)`, `@Target(FIELD)`) для опису заголовків CSV-стовпців.
- `WeatherReadingRecord` — модель запису Варіанта 18 (`date`, `temperature`, `humidity`, `pressure`, `wind`) із перевіркою інваріантів, `equals`/`hashCode` та відновленням `fromCsv` / `fromFields`.
- `CsvExporter` — універсальний рефлексивний експортер плоских класів у `UTF-8` CSV через `Path` і `Files` із детермінованим сортуванням імен полів та екрануванням спецсимволів.
- `CsvParser` — документний парсер CSV на базі скінченного автомата (підтримує коми, подвійні лапки та багаторядкові значення всередині лапок).
- `WeatherReading` / `DailyReading` / `StormReading` / `WeatherReport` — поліморфна ієрархія та чисті потокові запити з попередніх робіт.

## Збірка, перевірка та запуск

```powershell
.\mvnw.cmd clean verify package
java -jar target\lab01-1.0.0.jar