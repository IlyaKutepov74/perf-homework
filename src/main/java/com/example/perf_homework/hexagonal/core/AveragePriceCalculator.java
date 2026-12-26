package com.example.perf_homework.hexagonal.core;

import com.example.perf_homework.hexagonal.domain.PriceRecord;
import com.example.perf_homework.hexagonal.domain.PriceStats;
import com.example.perf_homework.hexagonal.port.CalculateAveragePriceUseCase;
import com.example.perf_homework.hexagonal.port.PriceDataProviderPort;
import com.example.perf_homework.hexagonal.port.ResultPublisherPort;

import java.util.List;

public class AveragePriceCalculator implements CalculateAveragePriceUseCase {

    private final PriceDataProviderPort dataProvider;
    private final ResultPublisherPort resultPublisher;

    public AveragePriceCalculator(PriceDataProviderPort dataProvider,
                                  ResultPublisherPort resultPublisher) {
        this.dataProvider = dataProvider;
        this.resultPublisher = resultPublisher;
    }

    @Override
    public PriceStats calculateAveragePrice() {
        List<PriceRecord> records = dataProvider.fetchPrices();

        if (records == null || records.isEmpty()) {
            PriceStats empty = new PriceStats(0, 0, 0, 0);
            resultPublisher.publish(empty);
            return empty;
        }

        double average = records.stream()
                .mapToDouble(PriceRecord::getPrice)
                .average()
                .orElse(0.0);

        double min = records.stream()
                .mapToDouble(PriceRecord::getPrice)
                .min()
                .orElse(0.0);

        double max = records.stream()
                .mapToDouble(PriceRecord::getPrice)
                .max()
                .orElse(0.0);

        PriceStats stats = new PriceStats(average, min, max, records.size());
        resultPublisher.publish(stats);
        return stats;
    }
}