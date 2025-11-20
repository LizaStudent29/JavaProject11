package org.example.forkjoin;

import java.util.List;
import java.util.concurrent.RecursiveTask;

/**
 * Рекурсивная задача Fork/Join для подсчёта суммарного количества агрегированных элементов.
 *
 * На вход подаётся список AggregatedElement, каждый из которых содержит поле count.
 * Задача рекурсивно разбивает диапазон на подзадачи (батчи) до тех пор, пока размер
 * диапазона не станет меньше или равен THRESHOLD. Далее подсчёт выполняется последовательно.
 */
public class AggregatedCountTask extends RecursiveTask<Long> {

    private static final int THRESHOLD = 100; // размер батча

    private final List<AggregatedElement> elements;
    private final int start;
    private final int end; // не включительно

    public AggregatedCountTask(List<AggregatedElement> elements, int start, int end) {
        this.elements = elements;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Long compute() {
        int length = end - start;
        if (length <= THRESHOLD) {
            // базовый случай: считаем последовательно
            long sum = 0;
            for (int i = start; i < end; i++) {
                sum += elements.get(i).getCount();
            }
            System.out.printf("Обработка батча [%d, %d) в потоке %s, сумма=%d%n",
                    start, end, Thread.currentThread().getName(), sum);
            return sum;
        } else {
            // рекурсивное разбиение задачи на две подзадачи
            int mid = start + length / 2;
            AggregatedCountTask leftTask = new AggregatedCountTask(elements, start, mid);
            AggregatedCountTask rightTask = new AggregatedCountTask(elements, mid, end);

            // fork/join: сначала форкаем одну задачу, вторую выполняем в текущем потоке
            leftTask.fork();
            long rightResult = rightTask.compute();
            long leftResult = leftTask.join();

            return leftResult + rightResult;
        }
    }
}
