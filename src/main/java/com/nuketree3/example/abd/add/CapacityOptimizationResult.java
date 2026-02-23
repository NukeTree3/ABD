package com.nuketree3.example.abd.add;

import lombok.Data;

import java.util.Map;

@Data
public class CapacityOptimizationResult {
    private int currentCapacity;
    private int recommendedCapacity;
    private double currentBlockingProbability;
    private double targetBlockingProbability;
    private double arrivalRate; // λ
    private double serviceRate; // μ
    private double improvementPercentage;

    public Map<String, Object> toMap() {
        return Map.of(
                "Текущая вместимость", currentCapacity,
                "Рекомендуемая вместимость", recommendedCapacity,
                "Текущая вероятность отказа", String.format("%.2f%%", currentBlockingProbability * 100),
                "Целевая вероятность отказа", String.format("%.2f%%", targetBlockingProbability * 100),
                "Интенсивность поступления (λ)", String.format("%.3f", arrivalRate),
                "Интенсивность обслуживания (μ)", String.format("%.3f", serviceRate),
                "Улучшение", String.format("%.1f%%", improvementPercentage)
        );
    }
}