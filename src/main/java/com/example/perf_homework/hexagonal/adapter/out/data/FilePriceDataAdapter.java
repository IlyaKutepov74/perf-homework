package com.example.perf_homework.hexagonal.adapter.out.data;

import com.example.perf_homework.hexagonal.domain.PriceRecord;
import com.example.perf_homework.hexagonal.port.PriceDataProviderPort;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component("filePriceDataAdapter")
public class FilePriceDataAdapter implements PriceDataProviderPort {

    @Override
    public List<PriceRecord> fetchPrices() {
        List<PriceRecord> result = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource("prices.txt");
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    String[] parts = line.split(";");
                    if (parts.length == 2) {
                        result.add(new PriceRecord(parts[0].trim(), Double.parseDouble(parts[1].trim())));
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения prices.txt", e);
        }
        return result;
    }
}