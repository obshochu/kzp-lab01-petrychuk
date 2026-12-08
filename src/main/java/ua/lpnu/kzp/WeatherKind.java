package ua.lpnu.kzp;

/**
 * Категорія метеорологічного спостереження.
 */
public enum WeatherKind {
    DAILY("щоденний"),
    STORM("штормовий");

    private final String label;

    /**
     * Створює константу категорії спостереження з текстовим підписом.
     *
     * @param label текстове подання категорії для звіту
     */
    WeatherKind(String label) {
        this.label = label;
    }

    /**
     * Повертає текстове подання категорії для звіту.
     *
     * @return опис категорії українською мовою
     */
    public String label() {
        return label;
    }
}