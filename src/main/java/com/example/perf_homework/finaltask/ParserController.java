package com.example.perf_homework.finaltask;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parser")
public class ParserController {

    private final RateParserService service;

    public ParserController(RateParserService service) {
        this.service = service;
    }

    // Эндпоинт для JMeter: полный цикл (fetch -> parse -> save optimized)
    @PostMapping("/run")
    public Map<String, Object> run(@RequestParam(defaultValue = "500") int count,
                                   @RequestParam(defaultValue = "parallel") String mode) {
        long start = System.nanoTime();
        List<RateDto> raw = service.fetchRawRates(count);
        List<RateDto> parsed;
        if ("sequential".equalsIgnoreCase(mode)) {
            parsed = service.parseSequential(raw);
        } else if ("pool".equalsIgnoreCase(mode)) {
            parsed = service.parseWithBoundedPool(raw);
        } else {
            parsed = service.parseParallelStream(raw);
        }
        service.updateCache(parsed);
        int saved = service.saveOptimizedBatch(parsed);
        long ms = (System.nanoTime() - start) / 1_000_000;
        return Map.of("mode", mode, "fetched", count, "parsed", parsed.size(), "saved", saved, "timeMs", ms);
    }

    // Демонстрация N+1 vs batch
    @PostMapping("/n-plus-one")
    public Map<String, Object> nPlusOne(@RequestParam(defaultValue = "200") int count) {
        List<RateDto> raw = service.fetchRawRates(count);
        long start = System.nanoTime();
        int saved = service.saveNaiveNPlusOne(raw);
        long ms = (System.nanoTime() - start) / 1_000_000;
        return Map.of("saved", saved, "timeMs", ms);
    }

    @PostMapping("/batch")
    public Map<String, Object> batch(@RequestParam(defaultValue = "200") int count) {
        List<RateDto> raw = service.fetchRawRates(count);
        long start = System.nanoTime();
        int saved = service.saveOptimizedBatch(raw);
        long ms = (System.nanoTime() - start) / 1_000_000;
        return Map.of("saved", saved, "timeMs", ms);
    }

    @GetMapping("/cache")
    public List<RateDto> cache() {
        return service.getLatestFromCache();
    }

    @GetMapping("/history")
    public List<ExchangeRateEntity> history(@RequestParam(defaultValue = "USD-0") String currency,
                                            @RequestParam(defaultValue = "7") int days) {
        return service.findRecent(currency, days);
    }
}