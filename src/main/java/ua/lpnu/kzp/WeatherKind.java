package ua.lpnu.kzp;

/**
 * Категорія метеорологічного спостереження (Варіант 18).
 */
public enum WeatherKind {
    DAILY("щоденний"),
    STORM("штормовий");

    private final String label;

    WeatherKind(String label) {
        this.label = label;
    }

    /** Повертає текстову назву категорії спостереження. */
    public String label() {
        return label;
    }
}