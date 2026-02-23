package com.nuketree3.example.abd.add.network;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class NetworkAnalysisResult {
    private LocalDateTime timestamp;
    private long simulationTimeMillis;

    private Map<String, Object> networkTopology;
    private List<String> criticalPaths;
    private List<String> bottlenecks;

    private Map<String, Double> flowDistribution;
    private Map<String, Double> nodeLoad;

    private int nodeCount;
    private int edgeCount;
    private double graphDensity;
    private double averagePathLength;

    private List<ChartData> performanceCharts;

    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== АНАЛИЗ СЕТИ ===\n");
        sb.append("Время: ").append(timestamp).append("\n");
        sb.append("Время симуляции: ").append(formatTime(simulationTimeMillis)).append("\n\n");

        sb.append("СТРУКТУРА СЕТИ:\n");
        sb.append("- Узлов (Producer): ").append(nodeCount).append("\n");
        sb.append("- Связей (Connector): ").append(edgeCount).append("\n");
        sb.append("- Плотность графа: ").append(String.format("%.3f", graphDensity)).append("\n");

        if (!criticalPaths.isEmpty()) {
            sb.append("\nКРИТИЧЕСКИЕ ПУТИ:\n");
            for (int i = 0; i < criticalPaths.size(); i++) {
                sb.append("  ").append(i + 1).append(". ").append(criticalPaths.get(i)).append("\n");
            }
        }

        if (!bottlenecks.isEmpty()) {
            sb.append("\nУЗКИЕ МЕСТА:\n");
            for (String bottleneck : bottlenecks) {
                sb.append("  • ").append(bottleneck).append("\n");
            }
        }

        sb.append("\nРАСПРЕДЕЛЕНИЕ ПОТОКОВ:\n");
        flowDistribution.forEach((key, value) ->
                sb.append("  ").append(key).append(": ").append(String.format("%.1f%%", value * 100)).append("\n"));

        return sb.toString();
    }

    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
    }
}