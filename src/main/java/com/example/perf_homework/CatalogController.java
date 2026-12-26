package com.example.perf_homework;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/items")
    public List<CatalogItem> getItems() {
        return service.getHotCatalog();
    }

    @PutMapping("/items/{id}")
    public CatalogItem updateItem(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam int price) {
        return service.updateItem(id, name, price);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of("dbQueryCount", service.getDbQueryCount());
    }
}