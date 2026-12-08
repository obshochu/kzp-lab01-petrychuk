package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Типобезпечне параметризоване сховище об'єктів у пам'яті.
 *
 * @param <T> тип елементів, що зберігаються у сховищі
 */
public final class Repository<T> {

    private final List<T> items = new ArrayList<>();

    /**
     * Додає непорожній елемент до сховища.
     *
     * @param item об'єкт для збереження (не може бути {@code null})
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Запис сховища не може бути null"));
    }

    /**
     * Повертає незмінний знімок усіх збережених елементів.
     *
     * @return незмінний список елементів
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Повертає незмінний список елементів, що задовольняють переданий предикат.
     *
     * @param condition умова відбору елементів
     * @return незмінний список знайдених елементів
     */
    public List<T> find(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Умова пошуку не може бути null");
        return items.stream()
                .filter(condition)
                .toList();
    }
}