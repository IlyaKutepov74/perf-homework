package com.example.perf_homework.hexagonal.port;

import com.example.perf_homework.hexagonal.domain.PriceRecord;

import java.util.List;

public interface PriceDataProviderPort {
    List<PriceRecord> fetchPrices();
}