package org.example.forkjoin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

/**
 * Демонстрация использования Fork/Join Framework для подсчёта количества агрегированных элементов.
 *
 * Генерируется список AggregatedElement, каждый элемент содержит количество записей (count),
 * агрегированных из прошлых домашних заданий. Сначала выполняется последовательный подсчёт,
 * затем — параллельный с использованием ForkJoinPool и AggregatedCountTask.
 */
public class ForkJoinDemo {

    public static void main(String[] args) {
        int size = 10_000;
        List<AggregatedElement> elements = generateTestData(size);

        // Последовательный подсчёт
        long sequentialStart = System.currentTimeMillis();
        long sequentialSum = sequentialCount(elements);
        long sequentialTime = System.currentTimeMillis() - sequentialStart;

        System.out.println("Последовательный подсчёт: сумма=" + sequentialSum +
                ", время=" + sequentialTime + " мс");

        // Параллельный подсчёт через ForkJoin
        ForkJoinPool pool = new ForkJoinPool(); // используем общий пул по умолчанию

        AggregatedCountTask rootTask = new AggregatedCountTask(elements, 0, elements.size());

        long forkJoinStart = System.currentTimeMillis();
        long forkJoinSum = pool.invoke(rootTask);
        long forkJoinTime = System.currentTimeMillis() - forkJoinStart;

        System.out.println("Fork/Join подсчёт: сумма=" + forkJoinSum +
                ", время=" + forkJoinTime + " мс");

        if (sequentialSum == forkJoinSum) {
            System.out.println("Проверка: результаты совпадают ✔");
        } else {
            System.out.println("Проверка: результаты НЕ совпадают ✘");
        }

        System.out.println("Отношение времени sequential/forkJoin = " +
                (forkJoinTime > 0 ? String.format("%.2f", (double) sequentialTime / forkJoinTime) : "∞"));
    }

    /**
     * Генерация тестовых данных: каждый элемент содержит случайное количество агрегированных записей.
     */
    private static List<AggregatedElement> generateTestData(int size) {
        List<AggregatedElement> list = new ArrayList<>(size);
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            int count = 1 + random.nextInt(10); // от 1 до 10 агрегированных записей
            list.add(new AggregatedElement("elem-" + i, count));
        }
        return list;
    }

    /**
     * Последовательный подсчёт суммарного количества агрегированных элементов.
     */
    private static long sequentialCount(List<AggregatedElement> elements) {
        long sum = 0;
        for (AggregatedElement e : elements) {
            sum += e.getCount();
        }
        return sum;
    }
}
