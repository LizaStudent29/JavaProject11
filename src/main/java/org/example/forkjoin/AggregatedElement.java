package org.example.forkjoin;

/**
 * Условная сущность "агрегированный элемент" из прошлых домашних заданий.
 * Для простоты здесь только одно поле count, обозначающее количество записей,
 * агрегированных в данном элементе.
 */
public class AggregatedElement {

    private final String id;
    private final int count;

    public AggregatedElement(String id, int count) {
        this.id = id;
        this.count = count;
    }

    public String getId() {
        return id;
    }

    public int getCount() {
        return count;
    }

    @Override
    public String toString() {
        return "AggregatedElement{" +
                "id='" + id + '\'' +
                ", count=" + count +
                '}';
    }
}
