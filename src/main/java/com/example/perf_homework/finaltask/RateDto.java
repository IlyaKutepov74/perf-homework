package com.example.perf_homework.finaltask;

import java.time.LocalDateTime;

public class RateDto {

    private String currencyCode;
    private double rate;
    private String source;
    private LocalDateTime parsedAt;

    public RateDto() {
    }

    public RateDto(String currencyCode, double rate, String source, LocalDateTime parsedAt) {
        this.currencyCode = currencyCode;
        this.rate = rate;
        this.source = source;
        this.parsedAt = parsedAt;
    }

    public String getCurrencyCode() { return currencyCode; }
    public double getRate() { return rate; }
    public String getSource() { return source; }
    public LocalDateTime getParsedAt() { return parsedAt; }
}