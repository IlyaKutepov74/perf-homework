package com.example.perf_homework.dbcompare.service;

import com.example.perf_homework.dbcompare.dto.OperationResult;
import com.example.perf_homework.dbcompare.jpa.ReviewJpaEntity;
import com.example.perf_homework.dbcompare.jpa.ReviewJpaRepository;
import com.example.perf_homework.dbcompare.mongo.ReviewMongoDoc;
import com.example.perf_homework.dbcompare.mongo.ReviewMongoRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DbCompareService {

    private final ReviewJpaRepository jpaRepository;
    private final ReviewMongoRepository mongoRepository;
    private final MongoTemplate mongoTemplate;

    public DbCompareService(ReviewJpaRepository jpaRepository,
                            ReviewMongoRepository mongoRepository,
                            MongoTemplate mongoTemplate) {
        this.jpaRepository = jpaRepository;
        this.mongoRepository = mongoRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public void clearAll() {
        jpaRepository.deleteAllInBatch();
        mongoTemplate.remove(new Query(), ReviewMongoDoc.class);
    }

    private List<ReviewJpaEntity> generateJpa(int count, LocalDateTime now) {
        List<ReviewJpaEntity> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int idx = i + 1;
            list.add(new ReviewJpaEntity(
                    "prod-" + (idx % 10),
                    "user-" + idx,
                    1 + (idx % 5),
                    "Review text #" + idx + " for product prod-" + (idx % 10),
                    now.minusHours(idx % 200)
            ));
        }
        return list;
    }

    private List<ReviewMongoDoc> generateMongo(int count, LocalDateTime now) {
        List<ReviewMongoDoc> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int idx = i + 1;
            list.add(new ReviewMongoDoc(
                    "prod-" + (idx % 10),
                    "user-" + idx,
                    1 + (idx % 5),
                    "Review text #" + idx + " for product prod-" + (idx % 10),
                    now.minusHours(idx % 200)
            ));
        }
        return list;
    }

    @Transactional
    public OperationResult measureBatchInsert(int count) {
        clearAll();
        LocalDateTime now = LocalDateTime.now();

        List<ReviewJpaEntity> jpaList = generateJpa(count, now);
        long t0 = System.nanoTime();
        jpaRepository.saveAll(jpaList);
        long jpaNs = System.nanoTime() - t0;

        List<ReviewMongoDoc> mongoList = generateMongo(count, now);
        long t1 = System.nanoTime();
        mongoTemplate.insertAll(mongoList);
        long mongoNs = System.nanoTime() - t1;

        double jpaMs = jpaNs / 1_000_000.0;
        double mongoMs = mongoNs / 1_000_000.0;

        return new OperationResult(
                "Batch insert (" + count + " records)",
                round(jpaMs), round(mongoMs),
                round(count / (jpaNs / 1_000_000_000.0)),
                round(count / (mongoNs / 1_000_000_000.0)),
                "JPA: saveAll (sequence + batch_size=50); Mongo: insertAll"
        );
    }

    public OperationResult measureSingleInsert(int iterations) {
        clearAll();
        LocalDateTime now = LocalDateTime.now();

        long jpaTotalNs = 0;
        for (int i = 0; i < iterations; i++) {
            ReviewJpaEntity e = new ReviewJpaEntity("prod-1", "user-" + i, 5, "single jpa " + i, now);
            long t = System.nanoTime();
            jpaRepository.save(e);
            jpaTotalNs += System.nanoTime() - t;
        }

        long mongoTotalNs = 0;
        for (int i = 0; i < iterations; i++) {
            ReviewMongoDoc d = new ReviewMongoDoc("prod-1", "user-" + i, 5, "single mongo " + i, now);
            long t = System.nanoTime();
            mongoTemplate.insert(d);
            mongoTotalNs += System.nanoTime() - t;
        }

        double jpaAvgMs = jpaTotalNs / (double) iterations / 1_000_000.0;
        double mongoAvgMs = mongoTotalNs / (double) iterations / 1_000_000.0;

        return new OperationResult(
                "Single insert (avg of " + iterations + ")",
                round(jpaAvgMs), round(mongoAvgMs),
                round(iterations / (jpaTotalNs / 1_000_000_000.0)),
                round(iterations / (mongoTotalNs / 1_000_000_000.0)),
                "Avg latency per insert"
        );
    }

    public Map<String, Object> runFullBenchmark() {
        int warmup = 20;
        int singleIterations = 30;
        int batchCount = 500;
        int readIterations = 100;
        int filterIterations = 50;

        // Warmup
        clearAll();
        LocalDateTime now = LocalDateTime.now();
        jpaRepository.saveAll(generateJpa(warmup, now));
        mongoTemplate.insertAll(generateMongo(warmup, now));
        clearAll();

        List<OperationResult> results = new ArrayList<>();

        // 1. Single insert
        results.add(measureSingleInsert(singleIterations));

        // 2. Batch insert + remember IDs
        clearAll();
        List<ReviewJpaEntity> jpaBatch = generateJpa(batchCount, now);
        long t0 = System.nanoTime();
        List<ReviewJpaEntity> savedJpa = jpaRepository.saveAll(jpaBatch);
        long jpaBatchNs = System.nanoTime() - t0;
        Long sampleJpaId = savedJpa.get(0).getId();

        List<ReviewMongoDoc> mongoBatch = generateMongo(batchCount, now);
        long t1 = System.nanoTime();
        mongoTemplate.insertAll(mongoBatch);
        long mongoBatchNs = System.nanoTime() - t1;
        String sampleMongoId = mongoBatch.get(0).getId();

        results.add(new OperationResult(
                "Batch insert (" + batchCount + ")",
                round(jpaBatchNs / 1_000_000.0),
                round(mongoBatchNs / 1_000_000.0),
                round(batchCount / (jpaBatchNs / 1_000_000_000.0)),
                round(batchCount / (mongoBatchNs / 1_000_000_000.0)),
                "JPA saveAll vs Mongo insertAll"
        ));

        // 3. Read by ID
        long jpaReadNs = 0;
        for (int i = 0; i < readIterations; i++) {
            long t = System.nanoTime();
            jpaRepository.findById(sampleJpaId);
            jpaReadNs += System.nanoTime() - t;
        }
        long mongoReadNs = 0;
        for (int i = 0; i < readIterations; i++) {
            long t = System.nanoTime();
            mongoRepository.findById(sampleMongoId);
            mongoReadNs += System.nanoTime() - t;
        }

        results.add(new OperationResult(
                "Read by ID (avg of " + readIterations + ")",
                round(jpaReadNs / (double) readIterations / 1_000_000.0),
                round(mongoReadNs / (double) readIterations / 1_000_000.0),
                round(readIterations / (jpaReadNs / 1_000_000_000.0)),
                round(readIterations / (mongoReadNs / 1_000_000_000.0)),
                "JPA findById vs Mongo findById"
        ));

        // 4. Filter read: productId + last 7 days
        LocalDateTime after = now.minusDays(7);
        String productId = "prod-1";

        long jpaFilterNs = 0;
        List<ReviewJpaEntity> jpaFiltered = null;
        for (int i = 0; i < filterIterations; i++) {
            long t = System.nanoTime();
            jpaFiltered = jpaRepository.findByProductIdAndCreatedAtAfterOrderByCreatedAtDesc(productId, after);
            jpaFilterNs += System.nanoTime() - t;
        }

        long mongoFilterNs = 0;
        List<ReviewMongoDoc> mongoFiltered = null;
        for (int i = 0; i < filterIterations; i++) {
            long t = System.nanoTime();
            mongoFiltered = mongoRepository.findByProductIdAndCreatedAtAfterOrderByCreatedAtDesc(productId, after);
            mongoFilterNs += System.nanoTime() - t;
        }

        int jpaCount = jpaFiltered == null ? 0 : jpaFiltered.size();
        int mongoCount = mongoFiltered == null ? 0 : mongoFiltered.size();

        results.add(new OperationResult(
                "Filter read (productId + last 7 days, avg of " + filterIterations + ")",
                round(jpaFilterNs / (double) filterIterations / 1_000_000.0),
                round(mongoFilterNs / (double) filterIterations / 1_000_000.0),
                round(filterIterations / (jpaFilterNs / 1_000_000_000.0)),
                round(filterIterations / (mongoFilterNs / 1_000_000_000.0)),
                "Matched records: JPA=" + jpaCount + ", Mongo=" + mongoCount
        ));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("entity", "ProductReview");
        response.put("recordsInBatch", batchCount);
        response.put("results", results);
        return response;
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}