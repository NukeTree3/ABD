package com.nuketree3.example.abd.add.network;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
public class ChartData {
    private String title;
    private String xAxisLabel;
    private String yAxisLabel;
    private List<DataPoint> dataPoints;

    @Data
    @AllArgsConstructor
    public static class DataPoint {
        private String label;
        private double value;
        private String color;
    }
}