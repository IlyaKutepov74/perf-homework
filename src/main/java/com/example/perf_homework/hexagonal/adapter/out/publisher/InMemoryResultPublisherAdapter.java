package com.example.perf_homework.hexagonal.adapter.out.publisher;

import com.example.perf_homework.hexagonal.domain.PriceStats;
import com.example.perf_homework.hexagonal.port.ResultPublisherPort;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicReference;

@Component("inMemoryResultPublisherAdapter")
public class InMemoryResultPublisherAdapter implements ResultPublisherPort {

    private final AtomicReference<PriceStats> lastStats = new AtomicReference<>();

    @Override
    public void publish(PriceStats stats) {
        lastStats.set(stats);
        System.out.println("[IN-MEMORY PUBLISHER] Последний результат: " + stats.getAverage());
    }

    public PriceStats getLastStats() {
        return lastStats.get();
    }
}