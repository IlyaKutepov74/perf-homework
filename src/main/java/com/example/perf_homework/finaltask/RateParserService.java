package com.example.perf_homework.finaltask;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class RateParserService {

    private final ExchangeRateRepository repository;
    private final ParserMetrics metrics;
    private final ObservationRegistry observationRegistry;

    // Bounded pool: фиксированный размер + ограниченная очередь (bounded context / ресурсы)
    private final ThreadPoolExecutor boundedExecutor;
    // Потокобезопасный кэш последних курсов (O(1) доступ)
    private final ConcurrentHashMap<String, RateDto> latestCache = new ConcurrentHashMap<>();

    public RateParserService(ExchangeRateRepository repository,
                             ParserMetrics metrics,
                             ObservationRegistry observationRegistry) {
        this.repository = repository;
        this.metrics = metrics;
        this.observationRegistry = observationRegistry;
        this.boundedExecutor = new ThreadPoolExecutor(
                4,
                8,
                60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(500),
                r -> new Thread(r, "parser-worker-" + System.nanoTime() % 1000),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    // Имитация "сырых" данных от внешнего источника
    public List<RateDto> fetchRawRates(int count) {
        return Observation.createNotStarted("parser.fetch", observationRegistry)
                .observe(() -> {
                    String[] currencies = {"USD", "EUR", "GBP", "JPY", "CNY", "CHF", "CAD", "AUD"};
                    List<RateDto> list = new ArrayList<>(count);
                    LocalDateTime now = LocalDateTime.now();
                    for (int i = 0; i < count; i++) {
                        String code = currencies[i % currencies.length] + "-" + (i % 50);
                        double rate = 70.0 + (i % 1000) * 0.01;
                        list.add(new RateDto(code, rate, "API", now.minusSeconds(i % 3600)));
                    }
                    return list;
                });
    }

    // Способ 1: последовательный for
    public List<RateDto> parseSequential(List<RateDto> raw) {
        return Observation.createNotStarted("parser.parse.sequential", observationRegistry)
                .observe(() -> {
                    long start = System.nanoTime();
                    List<RateDto> result = new ArrayList<>();
                    for (RateDto dto : raw) {
                        if (dto.getRate() > 0) {
                            result.add(new RateDto(dto.getCurrencyCode(), dto.getRate() * 1.0, dto.getSource(), dto.getParsedAt()));
                        }
                    }
                    metrics.recordDuration(System.nanoTime() - start);
                    return result;
                });
    }

    // Способ 2: parallelStream
    public List<RateDto> parseParallelStream(List<RateDto> raw) {
        return Observation.createNotStarted("parser.parse.parallelStream", observationRegistry)
                .observe(() -> {
                    long start = System.nanoTime();
                    List<RateDto> result = raw.parallelStream()
                            .filter(r -> r.getRate() > 0)
                            .map(r -> new RateDto(r.getCurrencyCode(), r.getRate() * 1.0, r.getSource(), r.getParsedAt()))
                            .collect(Collectors.toList());
                    metrics.recordDuration(System.nanoTime() - start);
                    return result;
                });
    }

    // Способ 3: bounded ThreadPoolExecutor + CompletableFuture (микросервисный подход с ограниченными ресурсами)
    public List<RateDto> parseWithBoundedPool(List<RateDto> raw) {
        return Observation.createNotStarted("parser.parse.boundedPool", observationRegistry)
                .observe(() -> {
                    long start = System.nanoTime();
                    int chunkSize = 250;
                    List<List<RateDto>> chunks = new ArrayList<>();
                    for (int i = 0; i < raw.size(); i += chunkSize) {
                        chunks.add(raw.subList(i, Math.min(i + chunkSize, raw.size())));
                    }
                    List<CompletableFuture<List<RateDto>>> futures = new ArrayList<>();
                    for (List<RateDto> chunk : chunks) {
                        futures.add(CompletableFuture.supplyAsync(() ->
                                chunk.stream()
                                        .filter(r -> r.getRate() > 0)
                                        .map(r -> new RateDto(r.getCurrencyCode(), r.getRate() * 1.0, r.getSource(), r.getParsedAt()))
                                        .collect(Collectors.toList()), boundedExecutor));
                    }
                    List<RateDto> result = futures.stream()
                            .flatMap(f -> f.join().stream())
                            .collect(Collectors.toList());
                    metrics.recordDuration(System.nanoTime() - start);
                    return result;
                });
    }

    // Обновление кэша через ConcurrentHashMap (O(1), без общей блокировки)
    public void updateCache(List<RateDto> rates) {
        for (RateDto r : rates) {
            latestCache.merge(r.getCurrencyCode(), r, (oldVal, newVal) ->
                    newVal.getParsedAt().isAfter(oldVal.getParsedAt()) ? newVal : oldVal);
        }
    }

    // Проблема N+1: сохранение по одной записи в цикле БЕЗ общей транзакции (каждый save = отдельный flush/commit)
    public int saveNaiveNPlusOne(List<RateDto> rates) {
        long start = System.nanoTime();
        int saved = 0;
        try {
            for (RateDto r : rates) {
                repository.save(new ExchangeRateEntity(r.getCurrencyCode(), r.getRate(), r.getSource(), r.getParsedAt()));
                saved++;
            }
            metrics.recordSuccess();
        } catch (Exception e) {
            metrics.recordError();
            throw e;
        } finally {
            metrics.recordDuration(System.nanoTime() - start);
            metrics.recordDbSaved(saved);
        }
        return saved;
    }

    // Оптимизированное сохранение: @Transactional + saveAll + batching (sequence allocationSize=50)
    @Transactional
    public int saveOptimizedBatch(List<RateDto> rates) {
        long start = System.nanoTime();
        try {
            List<ExchangeRateEntity> entities = rates.stream()
                    .map(r -> new ExchangeRateEntity(r.getCurrencyCode(), r.getRate(), r.getSource(), r.getParsedAt()))
                    .collect(Collectors.toList());
            List<ExchangeRateEntity> saved = repository.saveAll(entities);
            metrics.recordSuccess();
            metrics.recordDbSaved(saved.size());
            return saved.size();
        } catch (Exception e) {
            metrics.recordError();
            throw e;
        } finally {
            metrics.recordDuration(System.nanoTime() - start);
        }
    }

    public List<RateDto> getLatestFromCache() {
        return new ArrayList<>(latestCache.values());
    }

    public List<ExchangeRateEntity> findRecent(String currencyCode, int days) {
        return repository.findRecent(currencyCode, LocalDateTime.now().minusDays(days));
    }
}