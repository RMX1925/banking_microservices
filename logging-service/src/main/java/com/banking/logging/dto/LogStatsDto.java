package com.banking.logging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogStatsDto {

    private Long totalLogs;
    private Map<String, Long> logsByLevel;
    private Map<String, Long> logsByService;
    private Long errorCount;
    private Long warningCount;
    private String timeRange;
}
