package com.example.perf_homework.finaltask;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRateEntity, Long> {

    List<ExchangeRateEntity> findByCurrencyCodeAndParsedAtAfterOrderByParsedAtDesc(
            String currencyCode, LocalDateTime after);

    Optional<ExchangeRateEntity> findFirstByCurrencyCodeOrderByParsedAtDesc(String currencyCode);

    @Query("select r from ExchangeRateEntity r where r.currencyCode = :code and r.parsedAt >= :from")
    List<ExchangeRateEntity> findRecent(@Param("code") String code, @Param("from") LocalDateTime from);
}