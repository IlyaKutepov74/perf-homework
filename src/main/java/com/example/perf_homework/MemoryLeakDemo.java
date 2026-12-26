package com.example.perf_homework;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class MemoryLeakDemo {

    // Статическая коллекция — корень утечки: GC не может удалить объекты,
    // пока на них есть сильная ссылка из статического поля.
    private static final List<byte[]> LEAK_STORAGE = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        long pid = ProcessHandle.current().pid();
        System.out.println("PID процесса: " + pid);
        System.out.println("Запуск утечки памяти...");

        Runnable leakTask = () -> {
            while (true) {
                // Stream API создаёт массивы и складывает их в статический список
                IntStream.range(0, 20).forEach(i -> {
                    byte[] block = new byte[100 * 1024]; // 100 КБ
                    LEAK_STORAGE.add(block);
                });

                long usedMb = (Runtime.getRuntime().totalMemory()
                        - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                long freeMb = Runtime.getRuntime().freeMemory() / (1024 * 1024);

                System.out.printf("Поток %s | блоков: %d (~%d МБ) | freeHeap: %d МБ%n",
                        Thread.currentThread().getName(),
                        LEAK_STORAGE.size(),
                        LEAK_STORAGE.size() * 100 / 1024,
                        freeMb);

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };

        // Два потока ускоряют заполнение heap за 1–2 минуты при -Xmx256m
        Thread t1 = new Thread(leakTask, "leak-thread-1");
        Thread t2 = new Thread(leakTask, "leak-thread-2");
        t1.start();
        t2.start();

        t1.join();
        t2.join();
    }
}