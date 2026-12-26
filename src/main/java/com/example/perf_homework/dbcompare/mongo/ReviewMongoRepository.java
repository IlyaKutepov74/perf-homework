package com.example.perf_homework.dbcompare.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReviewMongoRepository extends MongoRepository<ReviewMongoDoc, String> {

    List<ReviewMongoDoc> findByProductIdAndCreatedAtAfterOrderByCreatedAtDesc(
            String productId, LocalDateTime after);
}