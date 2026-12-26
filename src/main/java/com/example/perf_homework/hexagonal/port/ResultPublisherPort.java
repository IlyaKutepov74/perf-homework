package com.example.perf_homework.hexagonal.port;

import com.example.perf_homework.hexagonal.domain.PriceStats;

public interface ResultPublisherPort {
    void publish(PriceStats stats);
}