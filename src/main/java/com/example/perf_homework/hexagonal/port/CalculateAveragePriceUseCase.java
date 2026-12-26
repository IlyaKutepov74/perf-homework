package com.example.perf_homework.hexagonal.port;

import com.example.perf_homework.hexagonal.domain.PriceStats;

public interface CalculateAveragePriceUseCase {
    PriceStats calculateAveragePrice();
}