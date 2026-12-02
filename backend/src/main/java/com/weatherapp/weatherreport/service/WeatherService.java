package com.weatherapp.weatherreport.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WeatherService {

    private final RestClient restClient = RestClient.create();

    @Value("${weather.api.key}")
    private String apiKey;

    @SuppressWarnings("unchecked")
    public Map<String, Object> getWeather(String city) {
        Map<String, Object> raw = restClient.get()
                .uri("https://api.openweathermap.org/data/2.5/weather?q={city}&units=metric&appid={key}", city, apiKey)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        Map<String, Object> main = (Map<String, Object>) raw.get("main");
        Map<String, Object> wind = (Map<String, Object>) raw.get("wind");
        Map<String, Object> sys = (Map<String, Object>) raw.get("sys");
        List<Map<String, Object>> weather = (List<Map<String, Object>>) raw.get("weather");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("city", raw.get("name"));
        result.put("country", sys.get("country"));
        result.put("temperature", main.get("temp"));
        result.put("feelsLike", main.get("feels_like"));
        result.put("humidity", main.get("humidity"));
        result.put("pressure", main.get("pressure"));
        result.put("windSpeed", wind.get("speed"));
        result.put("description", weather.get(0).get("description"));
        return result;
    }
}
