package com.example.perf_homework.hexagonal.core;

import com.example.perf_homework.hexagonal.domain.PriceRecord;
import com.example.perf_homework.hexagonal.domain.PriceStats;
import com.example.perf_homework.hexagonal.port.PriceDataProviderPort;
import com.example.perf_homework.hexagonal.port.ResultPublisherPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AveragePriceCalculatorTest {

    @Mock
    private PriceDataProviderPort dataProvider;

    @Mock
    private ResultPublisherPort resultPublisher;

    @Test
    void shouldCalculateAverageMinMaxAndPublishResult() {
        when(dataProvider.fetchPrices()).thenReturn(List.of(
                new PriceRecord("A", 100),
                new PriceRecord("B", 200),
                new PriceRecord("C", 300)
        ));

        AveragePriceCalculator calculator = new AveragePriceCalculator(dataProvider, resultPublisher);
        PriceStats result = calculator.calculateAveragePrice();

        assertEquals(200.0, result.getAverage(), 0.001);
        assertEquals(100.0, result.getMin(), 0.001);
        assertEquals(300.0, result.getMax(), 0.001);
        assertEquals(3, result.getCount());

        ArgumentCaptor<PriceStats> captor = ArgumentCaptor.forClass(PriceStats.class);
        verify(resultPublisher).publish(captor.capture());
        assertEquals(200.0, captor.getValue().getAverage(), 0.001);
    }

    @Test
    void shouldReturnZeroStatsWhenNoData() {
        when(dataProvider.fetchPrices()).thenReturn(List.of());

        AveragePriceCalculator calculator = new AveragePriceCalculator(dataProvider, resultPublisher);
        PriceStats result = calculator.calculateAveragePrice();

        assertEquals(0.0, result.getAverage(), 0.001);
        assertEquals(0, result.getCount());
        verify(resultPublisher).publish(result);
    }
}