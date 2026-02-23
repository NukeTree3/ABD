package com.nuketree3.example.abd.add;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class TMOAnalysisResult {
    private String analysisType;
    private LocalDateTime timestamp;
    private Map<String, Object> parameters;
    private Map<String, Object> results;
    private List<String> recommendations;

    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Анализ ТМО ===\n");
        sb.append("Тип анализа: ").append(analysisType).append("\n");
        sb.append("Время: ").append(timestamp).append("\n\n");
        sb.append("Параметры:\n");
        parameters.forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append("\n"));
        sb.append("\nРезультаты:\n");
        results.forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append("\n"));
        sb.append("\nРекомендации:\n");
        for (int i = 0; i < recommendations.size(); i++) {
            sb.append("  ").append(i + 1).append(". ").append(recommendations.get(i)).append("\n");
        }
        return sb.toString();
    }
}