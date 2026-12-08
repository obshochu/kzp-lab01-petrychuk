package ua.lpnu.kzp;

/**
 * Повідомляє про помилку зберігання, розбору CSV або рефлексивного експорту даних.
 */
public class DataStorageException extends Exception {

    /**
     * Створює виняток із текстовим поясненням помилки.
     *
     * @param message опис операції, під час якої виникла помилка
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Створює виняток із поясненням та збереженою першопричиною.
     *
     * @param message опис операції, під час якої виникла помилка
     * @param cause   технічна першопричина винятку
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}