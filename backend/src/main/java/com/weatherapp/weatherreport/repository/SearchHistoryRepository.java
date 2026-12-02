package com.weatherapp.weatherreport.repository;

import com.weatherapp.weatherreport.model.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findTop20ByUsernameOrderBySearchedAtDesc(String username);
}
