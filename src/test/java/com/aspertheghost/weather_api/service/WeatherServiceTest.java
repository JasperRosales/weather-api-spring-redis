package com.aspertheghost.weather_api.service;

import com.aspertheghost.weather_api.client.VisualCrossingClient;
import com.aspertheghost.weather_api.model.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    private VisualCrossingClient visualCrossingClient;

    @Mock
    private ReactiveRedisTemplate<String, WeatherResponse> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, WeatherResponse> valueOperations;

    private WeatherService weatherService;

    private static final long CACHE_TTL = 1800L;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        weatherService = new WeatherService(visualCrossingClient, redisTemplate, CACHE_TTL);
    }

    @Test
    void getWeather_CacheMiss_FetchesFromApiAndCaches() {
        String location = "Manila";
        String cacheKey = "weather:manila";
        WeatherResponse apiResponse = new WeatherResponse();
        apiResponse.setAddress(location);

        when(valueOperations.get(cacheKey)).thenReturn(Mono.empty());
        when(visualCrossingClient.getWeather(location)).thenReturn(Mono.just(apiResponse));
        when(valueOperations.set(eq(cacheKey), eq(apiResponse), any(Duration.class)))
                .thenReturn(Mono.just(true));

        StepVerifier.create(weatherService.getWeather(location))
                .expectNext(apiResponse)
                .verifyComplete();

        verify(valueOperations).get(cacheKey);
        verify(visualCrossingClient).getWeather(location);
        verify(valueOperations).set(eq(cacheKey), eq(apiResponse), eq(Duration.ofSeconds(CACHE_TTL)));
    }

    @Test
    void getWeather_ApiError_PropagatesError() {
        String location = "InvalidLocation";
        String cacheKey = "weather:invalidlocation";
        RuntimeException apiError = new RuntimeException("API Error");

        when(valueOperations.get(cacheKey)).thenReturn(Mono.empty());
        when(visualCrossingClient.getWeather(location)).thenReturn(Mono.error(apiError));

        StepVerifier.create(weatherService.getWeather(location))
                .expectError(RuntimeException.class)
                .verify();

        verify(valueOperations).get(cacheKey);
    }
}
