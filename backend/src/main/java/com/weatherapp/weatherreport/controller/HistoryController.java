package com.weatherapp.weatherreport.controller;

import com.weatherapp.weatherreport.model.SearchHistory;
import com.weatherapp.weatherreport.repository.SearchHistoryRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class HistoryController {

    private final SearchHistoryRepository historyRepository;

    public HistoryController(SearchHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @GetMapping("/history")
    public List<SearchHistory> history(Authentication authentication) {
        return historyRepository.findTop20ByUsernameOrderBySearchedAtDesc(authentication.getName());
    }
}
