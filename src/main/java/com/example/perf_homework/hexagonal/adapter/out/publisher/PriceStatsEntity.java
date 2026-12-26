package com.example.perf_homework.hexagonal.adapter.out.publisher;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "price_stats")
public class PriceStatsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double average;
    private double min;
    private double max;
    private int count;
    private LocalDateTime createdAt;

    public PriceStatsEntity() {
    }

    public PriceStatsEntity(double average, double min, double max, int count) {
        this.average = average;
        this.min = min;
        this.max = max;
        this.count = count;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public double getAverage() { return average; }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public int getCount() { return count; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}