package com.example.perf_homework;

import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.*;

@RestController
@RequestMapping("/api/parse")
public class ParseController {

    private final Map<String, Map<String, Object>> tasks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);

    @PostMapping("/start")
    public Map<String, Object> start(@RequestParam(defaultValue = "5000") long delayMs) {
        String taskId = UUID.randomUUID().toString();

        Map<String, Object> task = new ConcurrentHashMap<>();
        task.put("status", "PROCESSING");
        tasks.put(taskId, task);

        scheduler.schedule(() -> {
            task.put("status", "DONE");
            task.put("data", ParseWebSocketHandler.generateParsedData());
        }, delayMs, TimeUnit.MILLISECONDS);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("taskId", taskId);
        response.put("status", "PROCESSING");
        return response;
    }

    @GetMapping("/status/{taskId}")
    public Map<String, Object> status(@PathVariable String taskId) {
        Map<String, Object> task = tasks.get(taskId);
        if (task == null) {
            return Map.of("status", "NOT_FOUND");
        }
        return task;
    }
}