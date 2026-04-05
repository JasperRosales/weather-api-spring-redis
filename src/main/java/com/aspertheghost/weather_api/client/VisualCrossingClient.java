package com.aspertheghost.weather_api.client;

import com.aspertheghost.weather_api.model.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
public class VisualCrossingClient {

    private final WebClient webClient;
    private final String apiKey;
    private final String unitGroup;
    private final String contentType;

    public VisualCrossingClient(
            @Value("${weather.api.base-url}") String baseUrl,
            @Value("${weather.api.key}") String apiKey,
            @Value("${weather.api.unit-group}") String unitGroup,
            @Value("${weather.api.content-type}") String contentType) {
        
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.apiKey = apiKey;
        this.unitGroup = unitGroup;
        this.contentType = contentType;
    }

    public Mono<WeatherResponse> getWeather(String location) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/{location}")
                        .queryParam("unitGroup", unitGroup)
                        .queryParam("key", apiKey)
                        .queryParam("contentType", contentType)
                        .build(location))
                .retrieve()
                .bodyToMono(WeatherResponse.class)
                .timeout(Duration.ofSeconds(10))
                .retryWhen(Retry.fixedDelay(2, Duration.ofSeconds(1))
                        .filter(throwable -> !(throwable instanceof WebClientResponseException.BadRequest)))
                .onErrorMap(WebClientResponseException.class, ex -> 
                    new RuntimeException("Failed to fetch weather data: " + ex.getMessage(), ex))
                .onErrorMap(throwable -> !(throwable instanceof RuntimeException), 
                    ex -> new RuntimeException("Unexpected error calling weather API", ex));
    }
}
