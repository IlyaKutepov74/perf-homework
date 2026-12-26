package com.example.perf_homework;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CatalogService {

    private final Map<Long, CatalogItem> db = new LinkedHashMap<>();
    private final AtomicInteger dbQueryCount = new AtomicInteger(0);

    public CatalogService() {
        db.put(1L, new CatalogItem(1L, "Laptop Pro", 1200));
        db.put(2L, new CatalogItem(2L, "Mechanical Keyboard", 150));
        db.put(3L, new CatalogItem(3L, "Monitor 27", 350));
        db.put(4L, new CatalogItem(4L, "Mouse Wireless", 60));
        db.put(5L, new CatalogItem(5L, "Dock Station", 180));
    }

    @Cacheable(value = "catalog", key = "'all'")
    public List<CatalogItem> getHotCatalog() {
        dbQueryCount.incrementAndGet();
        System.out.println("[DB QUERY] getHotCatalog() -> реальный запрос к БД. Всего: " + dbQueryCount.get());
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new ArrayList<>(db.values());
    }

    @CacheEvict(value = "catalog", key = "'all'")
    public CatalogItem updateItem(Long id, String newName, int newPrice) {
        System.out.println("[DB UPDATE] updateItem id=" + id);
        CatalogItem item = db.get(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + id);
        }
        item.setName(newName);
        item.setPrice(newPrice);
        return item;
    }

    public int getDbQueryCount() {
        return dbQueryCount.get();
    }
}