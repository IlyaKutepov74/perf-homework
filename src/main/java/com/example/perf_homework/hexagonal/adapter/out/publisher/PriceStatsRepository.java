package com.example.perf_homework.hexagonal.adapter.out.publisher;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceStatsRepository extends JpaRepository<PriceStatsEntity, Long> {
}