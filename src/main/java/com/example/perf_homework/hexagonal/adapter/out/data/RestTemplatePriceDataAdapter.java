package com.example.perf_homework.hexagonal.adapter.out.data;

import com.example.perf_homework.hexagonal.domain.PriceRecord;
import com.example.perf_homework.hexagonal.port.PriceDataProviderPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component("restTemplatePriceDataAdapter")
public class RestTemplatePriceDataAdapter implements PriceDataProviderPort {

    private final RestTemplate restTemplate;
    private final String pricesUrl;

    public RestTemplatePriceDataAdapter(
            RestTemplate restTemplate,
            @Value("${server.port:8080}") int serverPort) {
        this.restTemplate = restTemplate;
        this.pricesUrl = "http://localhost:" + serverPort + "/api/hex/raw-prices";
    }

    @Override
    public List<PriceRecord> fetchPrices() {
        PriceRecord[] response = restTemplate.getForObject(pricesUrl, PriceRecord[].class);
        return response == null ? List.of() : Arrays.asList(response);
    }
}