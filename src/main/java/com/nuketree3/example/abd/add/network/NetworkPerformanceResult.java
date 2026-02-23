package com.nuketree3.example.abd.add.network;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class NetworkPerformanceResult {
    private LocalDateTime timestamp;
    private long simulationTimeMillis;

    private double totalThroughput;
    private double averageUtilization;
    private double networkEfficiency;
    private double averageLatency;
    private double bottleneckSeverity;

    private Integer activeProducers;
    private Integer activeConnectors;
    private Integer totalCargosProcessed;
    private Integer currentCargosInTransit;

    private List<String> recommendations;

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("Время анализа", timestamp);
        map.put("Время симуляции (мс)", simulationTimeMillis);
        map.put("Общая пропускная способность", String.format("%.2f ед/сек", totalThroughput));
        map.put("Средняя загрузка сети", String.format("%.1f%%", averageUtilization * 100));
        map.put("Эффективность сети", String.format("%.1f%%", networkEfficiency * 100));
        map.put("Средняя задержка", String.format("%.2f сек", averageLatency));
        map.put("Степень узкого места", String.format("%.1f%%", bottleneckSeverity * 100));
        map.put("Активные производители", activeProducers);
        map.put("Активные коннекторы", activeConnectors);
        map.put("Обработано грузов", totalCargosProcessed);
        map.put("Грузов в пути", currentCargosInTransit);
        return map;
    }
}