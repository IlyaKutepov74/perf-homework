package com.example.perf_homework.hexagonal.adapter.out.publisher;

import com.example.perf_homework.hexagonal.domain.PriceStats;
import com.example.perf_homework.hexagonal.port.ResultPublisherPort;
import org.springframework.stereotype.Component;

@Component("jpaResultPublisherAdapter")
public class JpaResultPublisherAdapter implements ResultPublisherPort {

    private final PriceStatsRepository repository;

    public JpaResultPublisherAdapter(PriceStatsRepository repository) {
        this.repository = repository;
    }

    @Override
    public void publish(PriceStats stats) {
        repository.save(new PriceStatsEntity(
                stats.getAverage(), stats.getMin(), stats.getMax(), stats.getCount()
        ));
        System.out.println("[JPA PUBLISHER] Сохранено в H2: " + stats.getAverage());
    }
}