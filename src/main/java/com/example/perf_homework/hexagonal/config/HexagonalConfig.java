package com.example.perf_homework.hexagonal.config;

import com.example.perf_homework.hexagonal.core.AveragePriceCalculator;
import com.example.perf_homework.hexagonal.port.CalculateAveragePriceUseCase;
import com.example.perf_homework.hexagonal.port.PriceDataProviderPort;
import com.example.perf_homework.hexagonal.port.ResultPublisherPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class HexagonalConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean("fileCalculateUseCase")
    public CalculateAveragePriceUseCase fileCalculateUseCase(
            @Qualifier("filePriceDataAdapter") PriceDataProviderPort dataProvider,
            ResultPublisherPort resultPublisher) {
        return new AveragePriceCalculator(dataProvider, resultPublisher);
    }

    @Bean("restCalculateUseCase")
    public CalculateAveragePriceUseCase restCalculateUseCase(
            @Qualifier("restTemplatePriceDataAdapter") PriceDataProviderPort dataProvider,
            ResultPublisherPort resultPublisher) {
        return new AveragePriceCalculator(dataProvider, resultPublisher);
    }
}