package com.example.perf_homework.dbcompare.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReviewJpaRepository extends JpaRepository<ReviewJpaEntity, Long> {

    List<ReviewJpaEntity> findByProductIdAndCreatedAtAfterOrderByCreatedAtDesc(
            String productId, LocalDateTime after);
}