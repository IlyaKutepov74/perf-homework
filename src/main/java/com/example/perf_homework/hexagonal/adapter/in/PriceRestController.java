package com.example.perf_homework.hexagonal.adapter.in;

import com.example.perf_homework.hexagonal.adapter.out.publisher.InMemoryResultPublisherAdapter;
import com.example.perf_homework.hexagonal.adapter.out.publisher.PriceStatsEntity;
import com.example.perf_homework.hexagonal.adapter.out.publisher.PriceStatsRepository;
import com.example.perf_homework.hexagonal.domain.PriceRecord;
import com.example.perf_homework.hexagonal.domain.PriceStats;
import com.example.perf_homework.hexagonal.port.CalculateAveragePriceUseCase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hex")
public class PriceRestController {

    private final CalculateAveragePriceUseCase fileUseCase;
    private final CalculateAveragePriceUseCase restUseCase;
    private final InMemoryResultPublisherAdapter inMemoryPublisher;
    private final PriceStatsRepository statsRepository;

    public PriceRestController(
            @Qualifier("fileCalculateUseCase") CalculateAveragePriceUseCase fileUseCase,
            @Qualifier("restCalculateUseCase") CalculateAveragePriceUseCase restUseCase,
            InMemoryResultPublisherAdapter inMemoryPublisher,
            PriceStatsRepository statsRepository) {
        this.fileUseCase = fileUseCase;
        this.restUseCase = restUseCase;
        this.inMemoryPublisher = inMemoryPublisher;
        this.statsRepository = statsRepository;
    }

    @GetMapping("/average")
    public PriceStats average(@RequestParam(defaultValue = "file") String source) {
        if ("rest".equalsIgnoreCase(source)) {
            return restUseCase.calculateAveragePrice();
        }
        return fileUseCase.calculateAveragePrice();
    }

    @GetMapping("/raw-prices")
    public List<PriceRecord> rawPrices() {
        return List.of(
                new PriceRecord("Laptop Pro", 1200),
                new PriceRecord("Mechanical Keyboard", 150),
                new PriceRecord("Monitor 27", 350),
                new PriceRecord("Mouse Wireless", 60),
                new PriceRecord("Dock Station", 180)
        );
    }

    @GetMapping("/last")
    public PriceStats last() {
        return inMemoryPublisher.getLastStats();
    }

    @GetMapping("/history")
    public List<PriceStatsEntity> history() {
        return statsRepository.findAll();
    }
}