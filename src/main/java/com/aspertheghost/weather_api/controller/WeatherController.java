package com.aspertheghost.weather_api.controller;

import com.aspertheghost.weather_api.model.WeatherResponse;
import com.aspertheghost.weather_api.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/{location}")
    public Mono<ResponseEntity<WeatherResponse>> getWeather(@PathVariable String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location parameter cannot be empty");
        }
        
        String sanitizedLocation = location.trim();
        
        if (sanitizedLocation.length() > 100) {
            throw new IllegalArgumentException("Location parameter is too long");
        }
        
        return weatherService.getWeather(sanitizedLocation)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
