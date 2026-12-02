package com.weatherapp.weatherreport.controller;

import com.weatherapp.weatherreport.model.SearchHistory;
import com.weatherapp.weatherreport.repository.SearchHistoryRepository;
import com.weatherapp.weatherreport.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class WeatherController {

    private final WeatherService weatherService;
    private final SearchHistoryRepository historyRepository;

    public WeatherController(WeatherService weatherService, SearchHistoryRepository historyRepository) {
        this.weatherService = weatherService;
        this.historyRepository = historyRepository;
    }

    @GetMapping("/weather")
    public ResponseEntity<?> weather(@RequestParam String city, Authentication authentication) {
        try {
            Map<String, Object> w = weatherService.getWeather(city);

            SearchHistory h = new SearchHistory();
            h.setUsername(authentication.getName());
            h.setCity((String) w.get("city"));
            h.setCountry((String) w.get("country"));
            h.setTemperature(toDouble(w.get("temperature")));
            h.setFeelsLike(toDouble(w.get("feelsLike")));
            h.setHumidity(w.get("humidity") == null ? null : ((Number) w.get("humidity")).intValue());
            h.setPressure(w.get("pressure") == null ? null : ((Number) w.get("pressure")).intValue());
            h.setWindSpeed(toDouble(w.get("windSpeed")));
            h.setDescription((String) w.get("description"));
            historyRepository.save(h);

            return ResponseEntity.ok(w);
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.status(404).body(Map.of("error", "City not found"));
        } catch (Exception e) {
            return ResponseEntity.status(502).body(Map.of("error", "Weather service unavailable"));
        }
    }

    private Double toDouble(Object value) {
        return value == null ? null : ((Number) value).doubleValue();
    }
}
