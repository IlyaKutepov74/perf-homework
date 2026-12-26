package com.example.perf_homework.finaltask;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class ParserMetrics {

    private final Counter successCounter;
    private final Counter errorCounter;
    private final Counter dbSavedCounter;
    private final Timer parseTimer;

    public ParserMetrics(MeterRegistry registry) {
        this.successCounter = Counter.builder("parser.tasks")
                .tag("status", "success")
                .description("Количество успешных парсингов")
                .register(registry);
        this.errorCounter = Counter.builder("parser.tasks")
                .tag("status", "error")
                .description("Количество ошибочных парсингов")
                .register(registry);
        this.dbSavedCounter = Counter.builder("parser.db.saved")
                .description("Количество записей, сохранённых в БД")
                .register(registry);
        this.parseTimer = Timer.builder("parser.duration")
                .description("Время выполнения парсинга")
                .publishPercentileHistogram()
                .register(registry);
    }

    public void recordSuccess() {
        successCounter.increment();
    }

    public void recordError() {
        errorCounter.increment();
    }

    public void recordDbSaved(long count) {
        dbSavedCounter.increment(count);
    }

    public void recordDuration(long nanos) {
        parseTimer.record(nanos, TimeUnit.NANOSECONDS);
    }
}