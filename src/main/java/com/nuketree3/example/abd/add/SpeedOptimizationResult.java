package com.nuketree3.example.abd.add;

import lombok.Data;

import java.util.Map;

@Data
public class SpeedOptimizationResult {
    private double currentSpeed;
    private double optimalSpeed;
    private double currentCost;
    private double optimalCost;
    private double costPerSpeedUnit;
    private double penaltyPerDelayUnit;
    private double costReductionPercentage;

    public Map<String, Object> toMap() {
        return Map.of(
                "Текущая скорость", String.format("%.3f", currentSpeed),
                "Оптимальная скорость", String.format("%.3f", optimalSpeed),
                "Текущая стоимость", String.format("%.2f", currentCost),
                "Оптимальная стоимость", String.format("%.2f", optimalCost),
                "Стоимость скорости", String.format("%.2f", costPerSpeedUnit),
                "Штраф за задержку", String.format("%.2f", penaltyPerDelayUnit),
                "Снижение затрат", String.format("%.1f%%", costReductionPercentage)
        );
    }
}