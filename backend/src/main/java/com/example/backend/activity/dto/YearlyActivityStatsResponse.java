package com.example.backend.activity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class YearlyActivityStatsResponse {

    private int year;
    private List<MonthlyStatsResponse> monthlyStats;  // Index 0-11 für Jan-Dez

}
