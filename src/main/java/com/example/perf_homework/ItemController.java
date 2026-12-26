package com.example.perf_homework;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final Map<Long, Map<String, Object>> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(0);

    public ItemController() {
        // Начальные данные, чтобы GET сразу возвращал список
        for (int i = 1; i <= 5; i++) {
            long id = idGen.incrementAndGet();
            Map<String, Object> item = new HashMap<>();
            item.put("id", id);
            item.put("name", "Item-" + i);
            item.put("price", 100 * i);
            storage.put(id, item);
        }
    }

    // GET /api/items — получить список всех элементов
    @GetMapping
    public List<Map<String, Object>> getAll() {
        return new ArrayList<>(storage.values());
    }

    // GET /api/items/{id} — получить один элемент
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        Map<String, Object> item = storage.get(id);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    // POST /api/items — создать элемент
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        long id = idGen.incrementAndGet();
        Map<String, Object> item = new HashMap<>();
        item.put("id", id);
        item.put("name", body.getOrDefault("name", "default"));
        item.put("price", body.getOrDefault("price", 0));
        storage.put(id, item);
        return ResponseEntity.ok(item);
    }

    // PUT /api/items/{id} — обновить элемент
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id,
                                                      @RequestBody Map<String, Object> body) {
        if (!storage.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        Map<String, Object> item = new HashMap<>();
        item.put("id", id);
        item.put("name", body.getOrDefault("name", "updated"));
        item.put("price", body.getOrDefault("price", 0));
        storage.put(id, item);
        return ResponseEntity.ok(item);
    }
}