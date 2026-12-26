package com.example.perf_homework.dbcompare.web;

import com.example.perf_homework.dbcompare.jpa.ReviewJpaEntity;
import com.example.perf_homework.dbcompare.jpa.ReviewJpaRepository;
import com.example.perf_homework.dbcompare.mongo.ReviewMongoDoc;
import com.example.perf_homework.dbcompare.mongo.ReviewMongoRepository;
import com.example.perf_homework.dbcompare.service.DbCompareService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dbcompare")
public class DbCompareController {

    private final DbCompareService service;
    private final ReviewJpaRepository jpaRepository;
    private final ReviewMongoRepository mongoRepository;

    public DbCompareController(DbCompareService service,
                               ReviewJpaRepository jpaRepository,
                               ReviewMongoRepository mongoRepository) {
        this.service = service;
        this.jpaRepository = jpaRepository;
        this.mongoRepository = mongoRepository;
    }

    @GetMapping("/benchmark")
    public Map<String, Object> benchmark() {
        return service.runFullBenchmark();
    }

    @DeleteMapping("/clear")
    public Map<String, Object> clear() {
        service.clearAll();
        return Map.of("status", "cleared");
    }

    @PostMapping("/single")
    public Map<String, Object> single(@RequestParam String db) {
        LocalDateTime now = LocalDateTime.now();
        if ("mongo".equalsIgnoreCase(db)) {
            ReviewMongoDoc doc = new ReviewMongoDoc("prod-1", "user-single", 5, "single insert", now);
            long t = System.nanoTime();
            doc = mongoRepository.save(doc);
            return Map.of("db", "mongo", "id", doc.getId(), "timeMs", (System.nanoTime() - t) / 1_000_000.0);
        } else {
            ReviewJpaEntity e = new ReviewJpaEntity("prod-1", "user-single", 5, "single insert", now);
            long t = System.nanoTime();
            e = jpaRepository.save(e);
            return Map.of("db", "jpa", "id", e.getId(), "timeMs", (System.nanoTime() - t) / 1_000_000.0);
        }
    }

    @GetMapping("/jpa/reviews")
    public List<ReviewJpaEntity> jpaFilter(@RequestParam(defaultValue = "prod-1") String productId,
                                           @RequestParam(defaultValue = "7") int days) {
        return jpaRepository.findByProductIdAndCreatedAtAfterOrderByCreatedAtDesc(
                productId, LocalDateTime.now().minusDays(days));
    }

    @GetMapping("/mongo/reviews")
    public List<ReviewMongoDoc> mongoFilter(@RequestParam(defaultValue = "prod-1") String productId,
                                            @RequestParam(defaultValue = "7") int days) {
        return mongoRepository.findByProductIdAndCreatedAtAfterOrderByCreatedAtDesc(
                productId, LocalDateTime.now().minusDays(days));
    }
}