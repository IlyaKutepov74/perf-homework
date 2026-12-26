package com.example.perf_homework.hexagonal.domain;

public class PriceStats {

    private double average;
    private double min;
    private double max;
    private int count;

    public PriceStats() {
    }

    public PriceStats(double average, double min, double max, int count) {
        this.average = average;
        this.min = min;
        this.max = max;
        this.count = count;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public double getMin() {
        return min;
    }

    public void setMin(double min) {
        this.min = min;
    }

    public double getMax() {
        return max;
    }

    public void setMax(double max) {
        this.max = max;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}