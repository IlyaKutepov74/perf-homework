package com.example.perf_homework;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SlowController {

    @GetMapping("/api/slow/platform")
    public ResponseEntity<String> slowPlatform() throws InterruptedException {
        Thread.sleep(1000); // имитация долгого запроса (1 секунда)
        return ResponseEntity.ok("platform thread: " + Thread.currentThread());
    }

    @GetMapping("/api/slow/virtual")
    public ResponseEntity<String> slowVirtual() throws InterruptedException {
        Thread.sleep(1000);
        return ResponseEntity.ok("virtual thread: " + Thread.currentThread());
    }
}
