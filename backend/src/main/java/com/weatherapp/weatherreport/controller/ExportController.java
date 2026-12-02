package com.weatherapp.weatherreport.controller;

import com.weatherapp.weatherreport.model.SearchHistory;
import com.weatherapp.weatherreport.repository.SearchHistoryRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final SearchHistoryRepository historyRepository;

    public ExportController(SearchHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(Authentication authentication) {
        List<SearchHistory> rows =
                historyRepository.findTop20ByUsernameOrderBySearchedAtDesc(authentication.getName());

        StringBuilder sb = new StringBuilder();
        sb.append("City,Country,Temperature (C),Feels Like (C),Humidity (%),Pressure (hPa),Wind (m/s),Description,Searched At\n");
        for (SearchHistory h : rows) {
            sb.append(esc(h.getCity())).append(',')
              .append(esc(h.getCountry())).append(',')
              .append(h.getTemperature()).append(',')
              .append(h.getFeelsLike()).append(',')
              .append(h.getHumidity()).append(',')
              .append(h.getPressure()).append(',')
              .append(h.getWindSpeed()).append(',')
              .append(esc(h.getDescription())).append(',')
              .append(h.getSearchedAt()).append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=weather-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String esc(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
