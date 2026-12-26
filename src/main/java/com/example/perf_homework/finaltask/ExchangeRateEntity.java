package com.example.perf_homework.finaltask;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "exchange_rates", indexes = {
        @Index(name = "idx_rate_currency_parsed", columnList = "currency_code, parsed_at"),
        @Index(name = "idx_rate_source", columnList = "source")
})
public class ExchangeRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rate_seq")
    @SequenceGenerator(name = "rate_seq", sequenceName = "rate_seq", allocationSize = 50)
    private Long id;

    @Column(name = "currency_code", nullable = false, length = 10)
    private String currencyCode;

    @Column(nullable = false)
    private double rate;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(name = "parsed_at", nullable = false)
    private LocalDateTime parsedAt;

    public ExchangeRateEntity() {
    }

    public ExchangeRateEntity(String currencyCode, double rate, String source, LocalDateTime parsedAt) {
        this.currencyCode = currencyCode;
        this.rate = rate;
        this.source = source;
        this.parsedAt = parsedAt;
    }

    public Long getId() { return id; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public double getRate() { return rate; }
    public void setRate(double rate) { this.rate = rate; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public LocalDateTime getParsedAt() { return parsedAt; }
    public void setParsedAt(LocalDateTime parsedAt) { this.parsedAt = parsedAt; }
}