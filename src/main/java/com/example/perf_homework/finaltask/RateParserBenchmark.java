package com.example.perf_homework.finaltask;

import org.openjdk.jmh.annotations.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@BenchmarkMode({Mode.AverageTime})
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
public class RateParserBenchmark {

    private List<RateDto> data;
    private Map<String, RateDto> syncMap;
    private Map<String, RateDto> concurrentMap;

    @Setup
    public void setup() {
        data = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < 10_000; i++) {
            data.add(new RateDto("CUR-" + (i % 100), 70.0 + i * 0.01, "API", now.minusSeconds(i)));
        }
        syncMap = Collections.synchronizedMap(new HashMap<>());
        concurrentMap = new java.util.concurrent.ConcurrentHashMap<>();
    }

    @Benchmark
    public List<RateDto> sequentialFor() {
        List<RateDto> res = new ArrayList<>();
        for (RateDto dto : data) {
            if (dto.getRate() > 0) res.add(new RateDto(dto.getCurrencyCode(), dto.getRate(), dto.getSource(), dto.getParsedAt()));
        }
        return res;
    }

    @Benchmark
    public List<RateDto> parallelStream() {
        return data.parallelStream()
                .filter(r -> r.getRate() > 0)
                .map(r -> new RateDto(r.getCurrencyCode(), r.getRate(), r.getSource(), r.getParsedAt()))
                .collect(Collectors.toList());
    }

    @Benchmark
    public Map<String, RateDto> mapSync() {
        for (RateDto dto : data) {
            synchronized (syncMap) {
                syncMap.put(dto.getCurrencyCode(), dto);
            }
        }
        return syncMap;
    }

    @Benchmark
    public Map<String, RateDto> mapConcurrent() {
        for (RateDto dto : data) {
            concurrentMap.put(dto.getCurrencyCode(), dto);
        }
        return concurrentMap;
    }
}