package com.aspertheghost.weather_api.service;

import com.aspertheghost.weather_api.client.VisualCrossingClient;
import com.aspertheghost.weather_api.model.WeatherResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class WeatherService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    private static final String CACHE_KEY_PREFIX = "weather:";

    private final VisualCrossingClient visualCrossingClient;
    private final ReactiveRedisTemplate<String, WeatherResponse> redisTemplate;
    private final long cacheTtl;

    public WeatherService(
            VisualCrossingClient visualCrossingClient,
            ReactiveRedisTemplate<String, WeatherResponse> redisTemplate,
            @Value("${weather.cache.ttl}") long cacheTtl) {
        this.visualCrossingClient = visualCrossingClient;
        this.redisTemplate = redisTemplate;
        this.cacheTtl = cacheTtl;
    }

    public Mono<WeatherResponse> getWeather(String location) {
        String cacheKey = CACHE_KEY_PREFIX + location.toLowerCase();

        return redisTemplate.opsForValue()
                .get(cacheKey)
                .doOnNext(cached -> logger.info("Cache HIT for location: {}", location))
                .switchIfEmpty(
                    fetchAndCacheWeather(location, cacheKey)
                )
                .doOnError(ex -> logger.error("Error getting weather for location: {}", location, ex));
    }

    private Mono<WeatherResponse> fetchAndCacheWeather(String location, String cacheKey) {
        logger.info("Cache MISS for location: {}", location);
        
        return visualCrossingClient.getWeather(location)
                .flatMap(response -> 
                    redisTemplate.opsForValue()
                            .set(cacheKey, response, Duration.ofSeconds(cacheTtl))
                            .doOnSuccess(success -> logger.info("Cached weather data for location: {}", location))
                            .thenReturn(response)
                )
                .onErrorResume(ex -> {
                    logger.error("Failed to cache weather data for location: {}", location, ex);
                    return visualCrossingClient.getWeather(location);
                });
    }
}
