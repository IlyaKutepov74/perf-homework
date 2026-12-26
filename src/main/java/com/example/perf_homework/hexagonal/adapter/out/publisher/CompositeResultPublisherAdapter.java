package com.example.perf_homework.hexagonal.adapter.out.publisher;

import com.example.perf_homework.hexagonal.domain.PriceStats;
import com.example.perf_homework.hexagonal.port.ResultPublisherPort;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class CompositeResultPublisherAdapter implements ResultPublisherPort {

    private final JpaResultPublisherAdapter jpaPublisher;
    private final InMemoryResultPublisherAdapter inMemoryPublisher;

    public CompositeResultPublisherAdapter(JpaResultPublisherAdapter jpaPublisher,
                                           InMemoryResultPublisherAdapter inMemoryPublisher) {
        this.jpaPublisher = jpaPublisher;
        this.inMemoryPublisher = inMemoryPublisher;
    }

    @Override
    public void publish(PriceStats stats) {
        jpaPublisher.publish(stats);
        inMemoryPublisher.publish(stats);
    }
}