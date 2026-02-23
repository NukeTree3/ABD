package com.nuketree3.example.abd.add.network;

import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.enums.ProducerStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class NetworkAnalyzers {

    public static NetworkPerformanceResult analyzeNetworkPerformance(
            List<Producer> producers,
            List<Connector> connectors,
            long simulationTimeMillis) {

        NetworkPerformanceResult result = new NetworkPerformanceResult();
        result.setTimestamp(LocalDateTime.now());
        result.setSimulationTimeMillis(simulationTimeMillis);

        double totalThroughput = calculateTotalThroughput(producers, connectors, simulationTimeMillis);
        result.setTotalThroughput(totalThroughput);

        result.setAverageUtilization(calculateAverageUtilization(connectors));

        result.setNetworkEfficiency(calculateNetworkEfficiency(producers, connectors));

        result.setAverageLatency(calculateAverageLatency(connectors));

        result.setBottleneckSeverity(calculateBottleneckSeverity(connectors));

        result.setActiveProducers(countActiveProducers(producers));
        result.setActiveConnectors(countActiveConnectors(connectors));
        result.setTotalCargosProcessed(countTotalCargosProcessed(producers));
        result.setCurrentCargosInTransit(countCargosInTransit(connectors));

        result.setRecommendations(generateNetworkRecommendations(result));

        return result;
    }

    public static NetworkAnalysisResult analyzeNetworkStructure(
            List<Producer> producers,
            List<Connector> connectors,
            long simulationTimeMillis) {

        NetworkAnalysisResult result = new NetworkAnalysisResult();
        result.setTimestamp(LocalDateTime.now());
        result.setSimulationTimeMillis(simulationTimeMillis);

        result.setNodeCount(producers.size());
        result.setEdgeCount(connectors.size());
        result.setGraphDensity(calculateGraphDensity(producers.size(), connectors.size()));

        result.setNetworkTopology(analyzeTopology(producers, connectors));
        result.setCriticalPaths(findCriticalPaths(producers, connectors));
        result.setBottlenecks(identifyBottlenecks(connectors));

        result.setFlowDistribution(calculateFlowDistribution(producers, connectors));
        result.setNodeLoad(calculateNodeLoad(producers));

        result.setAveragePathLength(calculateAveragePathLength(producers, connectors));

        result.setPerformanceCharts(prepareChartsData(producers, connectors));

        return result;
    }

    private static double calculateTotalThroughput(List<Producer> producers, List<Connector> connectors, long timeMillis) {
        int totalCargos = producers.stream()
                .mapToInt(p -> p.getCargoStorageOutput().values().stream().mapToInt(Integer::intValue).sum())
                .sum();

        totalCargos += connectors.stream()
                .mapToInt(c -> c.getCargosPositions().size())
                .sum();

        double timeSeconds = timeMillis / 1000.0;
        return timeSeconds > 0 ? totalCargos / timeSeconds : 0;
    }

    private static double calculateAverageUtilization(List<Connector> connectors) {
        if (connectors.isEmpty()) return 0;

        double totalUtilization = connectors.stream()
                .mapToDouble(c -> (double) c.getCargosPositions().size() / c.getConcurrentCapacity())
                .average()
                .orElse(0);

        return Math.min(totalUtilization, 1.0);
    }

    private static double calculateNetworkEfficiency(List<Producer> producers, List<Connector> connectors) {
        int processed = producers.stream()
                .mapToInt(p -> p.getCargoStorageInput().values().stream().mapToInt(Integer::intValue).sum())
                .sum();

        int capacity = connectors.stream()
                .mapToInt(Connector::getConcurrentCapacity)
                .sum();

        long timeUnits = connectors.stream()
                .mapToLong(c -> (long) (c.getCargosPositions().size() / c.getMovementSpeed()))
                .sum();

        int maxPossible = (int) (capacity * timeUnits);

        return maxPossible > 0 ? (double) processed / maxPossible : 0;
    }

    private static double calculateAverageLatency(List<Connector> connectors) {
        if (connectors.isEmpty()) return 0;

        return connectors.stream()
                .mapToDouble(c -> 1.0 / c.getMovementSpeed())
                .average()
                .orElse(0);
    }

    private static double calculateBottleneckSeverity(List<Connector> connectors) {
        if (connectors.isEmpty()) return 0;

        double maxLoad = connectors.stream()
                .mapToDouble(c -> (double) c.getCargosPositions().size() / c.getConcurrentCapacity())
                .max()
                .orElse(0);

        long overloaded = connectors.stream()
                .filter(c -> (double) c.getCargosPositions().size() / c.getConcurrentCapacity() > 0.8)
                .count();

        double severity = maxLoad * 0.7 + ((double) overloaded / connectors.size()) * 0.3;
        return Math.min(severity, 1.0);
    }

    private static int countActiveProducers(List<Producer> producers) {
        return (int) producers.stream()
                .filter(p -> p.getStatus() == ProducerStatus.Crafting || !p.getCargoStorageOutput().isEmpty())
                .count();
    }

    private static int countActiveConnectors(List<Connector> connectors) {
        return (int) connectors.stream()
                .filter(c -> !c.getCargosPositions().isEmpty())
                .count();
    }

    private static int countTotalCargosProcessed(List<Producer> producers) {
        return producers.stream()
                .mapToInt(p -> p.getCargoStorageInput().values().stream().mapToInt(Integer::intValue).sum())
                .sum();
    }

    private static int countCargosInTransit(List<Connector> connectors) {
        return connectors.stream()
                .mapToInt(c -> c.getCargosPositions().size())
                .sum();
    }

    private static List<String> generateNetworkRecommendations(NetworkPerformanceResult result) {
        List<String> recommendations = new ArrayList<>();

        if (result.getBottleneckSeverity() > 0.7) {
            recommendations.add("⚠️ КРИТИЧЕСКОЕ УЗКОЕ МЕСТО! Увеличьте пропускную способность перегруженных коннекторов");
        }

        if (result.getAverageUtilization() < 0.3) {
            recommendations.add("ℹ️ Сеть недогружена. Рассмотрите возможность консолидации ресурсов");
        }

        if (result.getNetworkEfficiency() < 0.6) {
            recommendations.add("📉 Низкая эффективность сети. Оптимизируйте маршруты доставки");
        }

        if (result.getActiveProducers() < result.getActiveConnectors()) {
            recommendations.add("⚡ Дисбаланс: коннекторов больше чем активных производителей");
        }

        return recommendations;
    }

    private static double calculateGraphDensity(int nodes, int edges) {
        if (nodes <= 1) return 0;
        int maxEdges = nodes * (nodes - 1);
        return (double) edges / maxEdges;
    }

    private static Map<String, Object> analyzeTopology(List<Producer> producers, List<Connector> connectors) {
        Map<String, Object> topology = new HashMap<>();

        Map<String, Integer> inDegree = new HashMap<>();
        Map<String, Integer> outDegree = new HashMap<>();

        for (Connector conn : connectors) {
            if (conn.getStart() != null) {
                String startId = conn.getStart().getId();
                outDegree.put(startId, outDegree.getOrDefault(startId, 0) + 1);
            }
            if (conn.getEnd() != null) {
                String endId = conn.getEnd().getId();
                inDegree.put(endId, inDegree.getOrDefault(endId, 0) + 1);
            }
        }

        topology.put("Входящие связи", inDegree);
        topology.put("Исходящие связи", outDegree);

        return topology;
    }

    private static List<String> findCriticalPaths(List<Producer> producers, List<Connector> connectors) {
        List<String> criticalPaths = new ArrayList<>();

        connectors.stream()
                .filter(c -> c.getCargosPositions().size() > 0)
                .sorted((c1, c2) -> Integer.compare(c2.getCargosPositions().size(), c1.getCargosPositions().size()))
                .limit(3)
                .forEach(c -> {
                    String start = c.getStart() != null ? c.getStart().getId() : "Unknown";
                    String end = c.getEnd() != null ? c.getEnd().getId() : "Unknown";
                    criticalPaths.add(String.format("%s → %s (загрузка: %d/%d)",
                            start, end, c.getCargosPositions().size(), c.getConcurrentCapacity()));
                });

        return criticalPaths;
    }

    private static List<String> identifyBottlenecks(List<Connector> connectors) {
        return connectors.stream()
                .filter(c -> (double) c.getCargosPositions().size() / c.getConcurrentCapacity() > 0.8)
                .map(c -> String.format("Коннектор %s: %d/%d (%.0f%%)",
                        c.hashCode(),
                        c.getCargosPositions().size(),
                        c.getConcurrentCapacity(),
                        (double) c.getCargosPositions().size() / c.getConcurrentCapacity() * 100))
                .collect(Collectors.toList());
    }

    private static Map<String, Double> calculateFlowDistribution(List<Producer> producers, List<Connector> connectors) {
        Map<String, Double> distribution = new HashMap<>();

        Map<String, Integer> cargoCounts = new HashMap<>();

        for (Producer p : producers) {
            p.getCargoStorageInput().forEach((cargo, count) -> {
                String name = cargo.getName();
                cargoCounts.put(name, cargoCounts.getOrDefault(name, 0) + count);
            });
            p.getCargoStorageOutput().forEach((cargo, count) -> {
                String name = cargo.getName();
                cargoCounts.put(name, cargoCounts.getOrDefault(name, 0) + count);
            });
        }

        int total = cargoCounts.values().stream().mapToInt(Integer::intValue).sum();
        if (total > 0) {
            cargoCounts.forEach((name, count) -> {
                distribution.put(name, (double) count / total);
            });
        }

        return distribution;
    }

    private static Map<String, Double> calculateNodeLoad(List<Producer> producers) {
        Map<String, Double> load = new HashMap<>();

        for (Producer p : producers) {
            int input = p.getCargoStorageInput().values().stream().mapToInt(Integer::intValue).sum();
            int output = p.getCargoStorageOutput().values().stream().mapToInt(Integer::intValue).sum();
            double nodeLoad = (input + output) / 100.0; // Нормализация
            load.put(p.getId(), Math.min(nodeLoad, 1.0));
        }

        return load;
    }

    private static double calculateAveragePathLength(List<Producer> producers, List<Connector> connectors) {
        if (connectors.isEmpty()) return 0;

        return connectors.stream()
                .mapToDouble(c -> c.getMovementSpeed() > 0 ? 1.0 / c.getMovementSpeed() : 0)
                .average()
                .orElse(0);
    }

    private static List<ChartData> prepareChartsData(List<Producer> producers, List<Connector> connectors) {
        List<ChartData> charts = new ArrayList<>();

        ChartData connectorLoadChart = new ChartData();
        connectorLoadChart.setTitle("Загрузка коннекторов");
        connectorLoadChart.setXAxisLabel("Коннектор");
        connectorLoadChart.setYAxisLabel("Загрузка (%)");

        List<ChartData.DataPoint> loadPoints = new ArrayList<>();
        for (Connector c : connectors) {
            double load = (double) c.getCargosPositions().size() / c.getConcurrentCapacity() * 100;
            String color = load > 80 ? "#E74C3C" : load > 50 ? "#F39C12" : "#27AE60";
            loadPoints.add(new ChartData.DataPoint(
                    "C" + Integer.toHexString(c.hashCode()).substring(0, 4),
                    load,
                    color
            ));
        }
        connectorLoadChart.setDataPoints(loadPoints);
        charts.add(connectorLoadChart);

        ChartData producerActivityChart = new ChartData();
        producerActivityChart.setTitle("Активность производителей");
        producerActivityChart.setXAxisLabel("Producer");
        producerActivityChart.setYAxisLabel("Количество грузов");

        List<ChartData.DataPoint> activityPoints = new ArrayList<>();
        for (Producer p : producers) {
            int input = p.getCargoStorageInput().values().stream().mapToInt(Integer::intValue).sum();
            int output = p.getCargoStorageOutput().values().stream().mapToInt(Integer::intValue).sum();
            String status = p.getStatus() == ProducerStatus.Crafting ? "🔄" : "⏸️";
            activityPoints.add(new ChartData.DataPoint(
                    p.getId() + status,
                    input + output,
                    p.getStatus() == ProducerStatus.Crafting ? "#3498DB" : "#95A5A6"
            ));
        }
        producerActivityChart.setDataPoints(activityPoints);
        charts.add(producerActivityChart);

        return charts;
    }
}