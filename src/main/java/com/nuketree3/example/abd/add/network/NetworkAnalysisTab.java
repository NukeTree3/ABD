package com.nuketree3.example.abd.add.network;

import com.nuketree3.example.abd.domain.Stopwatch;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.view.connector.ConnectorVisualManager;
import com.nuketree3.example.abd.view.producer.ProducerVisualManager;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NetworkAnalysisTab extends Tab {

    private final ProducerVisualManager producerManager;
    private final ConnectorVisualManager connectorManager;
    private final Stopwatch stopwatch;

    private final TextArea resultArea = new TextArea();
    private final Button analyzePerformanceBtn = new Button("Анализ производительности");
    private final Button analyzeStructureBtn = new Button("Структурный анализ");
    private final Button exportReportBtn = new Button("Экспорт отчета");
    private final VBox chartContainer = new VBox(20);

    private NetworkPerformanceResult lastPerformanceResult;
    private NetworkAnalysisResult lastAnalysisResult;

    public NetworkAnalysisTab(ProducerVisualManager producerManager,
                              ConnectorVisualManager connectorManager,
                              Stopwatch stopwatch) {
        this.producerManager = producerManager;
        this.connectorManager = connectorManager;
        this.stopwatch = stopwatch;

        setText("Полный анализ");
        setClosable(false);

        createContent();
        setupEventHandlers();
    }

    private void createContent() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label title = new Label("Анализ производительности сети");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox controlPanel = new HBox(15);
        controlPanel.setAlignment(Pos.CENTER_LEFT);
        controlPanel.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 10;");

        Label timeLabel = new Label("Время симуляции:");
        Label timeValue = new Label();
        timeValue.textProperty().bind(stopwatch.displayTimeProperty());

        analyzePerformanceBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold;");
        analyzeStructureBtn.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-font-weight: bold;");
        exportReportBtn.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-font-weight: bold;");
        exportReportBtn.setDisable(true);

        controlPanel.getChildren().addAll(
                timeLabel, timeValue,
                new Separator(Orientation.VERTICAL),
                analyzePerformanceBtn, analyzeStructureBtn, exportReportBtn
        );

        SplitPane contentSplit = new SplitPane();
        contentSplit.setDividerPositions(0.4);

        VBox resultPanel = new VBox(10);
        resultPanel.setPadding(new Insets(10));

        Label resultTitle = new Label("Результаты анализа");
        resultTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");

        resultArea.setPrefHeight(400);
        resultArea.setEditable(false);
        resultArea.setWrapText(true);

        resultPanel.getChildren().addAll(resultTitle, resultArea);

        ScrollPane chartScroll = new ScrollPane(chartContainer);
        chartScroll.setFitToWidth(true);
        chartScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        contentSplit.getItems().addAll(resultPanel, chartScroll);

        root.getChildren().addAll(title, controlPanel, contentSplit);
        setContent(root);
    }

    private void setupEventHandlers() {
        analyzePerformanceBtn.setOnAction(e -> analyzePerformance());
        analyzeStructureBtn.setOnAction(e -> analyzeStructure());
        exportReportBtn.setOnAction(e -> exportReport());
    }

    private void analyzePerformance() {
        try {
            List<Producer> producers = producerManager.getProducers();
            List<Connector> connectors = connectorManager.getConnectors();
            long simulationTime = stopwatch.getElapsedMillis();

            NetworkPerformanceResult result = NetworkAnalyzers.analyzeNetworkPerformance(
                    producers, connectors, simulationTime
            );

            lastPerformanceResult = result;
            exportReportBtn.setDisable(false);

            displayPerformanceResult(result);

            createPerformanceCharts(producers, connectors);

        } catch (Exception ex) {
            showError("Ошибка при анализе производительности: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void analyzeStructure() {
        try {
            List<Producer> producers = producerManager.getProducers();
            List<Connector> connectors = connectorManager.getConnectors();
            long simulationTime = stopwatch.getElapsedMillis();

            NetworkAnalysisResult result = NetworkAnalyzers.analyzeNetworkStructure(
                    producers, connectors, simulationTime
            );

            lastAnalysisResult = result;
            exportReportBtn.setDisable(false);

            displayAnalysisResult(result);

            createStructureCharts(result);

        } catch (Exception ex) {
            showError("Ошибка при структурном анализе: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void displayPerformanceResult(NetworkPerformanceResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== АНАЛИЗ ПРОИЗВОДИТЕЛЬНОСТИ СЕТИ ===\n\n");

        result.toMap().forEach((key, value) -> {
            sb.append(String.format("%-30s: %s\n", key, value));
        });

        if (result.getRecommendations() != null && !result.getRecommendations().isEmpty()) {
            sb.append("\n=== РЕКОМЕНДАЦИИ ===\n");
            for (String rec : result.getRecommendations()) {
                sb.append("• ").append(rec).append("\n");
            }
        }

        resultArea.setText(sb.toString());
    }

    private void displayAnalysisResult(NetworkAnalysisResult result) {
        resultArea.setText(result.toFormattedString());
    }

    private void createPerformanceCharts(List<Producer> producers, List<Connector> connectors) {
        chartContainer.getChildren().clear();

        chartContainer.setStyle(
                "-fx-background-color: linear-gradient(to bottom, gray, gray);" +
                        "-fx-padding: 20;" +
                        "-fx-spacing: 20;"
        );

        BarChart<String, Number> loadChart = createBarChart(
                "Загрузка коннекторов",
                "Коннектор",
                "Загрузка (%)"
        );

        XYChart.Series<String, Number> loadSeries = new XYChart.Series<>();
        loadSeries.setName("Загрузка");

        for (Connector c : connectors) {
            double load = (double) c.getCargosPositions().size() / c.getConcurrentCapacity() * 100;
            String connName = "C" + Integer.toHexString(c.hashCode()).substring(0, 4);
            XYChart.Data<String, Number> data = new XYChart.Data<>(connName, load);

            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    if (load > 80) {
                        newNode.setStyle("-fx-bar-fill: #E74C3C;");
                    } else if (load > 50) {
                        newNode.setStyle("-fx-bar-fill: #F39C12;");
                    } else {
                        newNode.setStyle("-fx-bar-fill: #27AE60;");
                    }
                }
            });

            loadSeries.getData().add(data);
        }

        loadChart.getData().add(loadSeries);

        BarChart<String, Number> activityChart = createBarChart(
                "Активность производителей",
                "Producer",
                "Количество грузов"
        );

        XYChart.Series<String, Number> inputSeries = new XYChart.Series<>();
        inputSeries.setName("Входные");
        XYChart.Series<String, Number> outputSeries = new XYChart.Series<>();
        outputSeries.setName("Выходные");

        for (Producer p : producers) {
            int input = p.getCargoStorageInput().values().stream().mapToInt(Integer::intValue).sum();
            int output = p.getCargoStorageOutput().values().stream().mapToInt(Integer::intValue).sum();

            inputSeries.getData().add(new XYChart.Data<>(p.getId(), input));
            outputSeries.getData().add(new XYChart.Data<>(p.getId(), output));
        }

        activityChart.getData().addAll(inputSeries, outputSeries);

        PieChart distributionChart = new PieChart();
        distributionChart.setTitle("Распределение грузов по типам");
        distributionChart.setLabelsVisible(true);
        distributionChart.setLegendVisible(true);

        Map<String, Integer> cargoCounts = new HashMap<>();
        for (Producer p : producers) {
            p.getCargoStorageInput().forEach((cargo, count) -> {
                cargoCounts.put(cargo.getName(), cargoCounts.getOrDefault(cargo.getName(), 0) + count);
            });
            p.getCargoStorageOutput().forEach((cargo, count) -> {
                cargoCounts.put(cargo.getName(), cargoCounts.getOrDefault(cargo.getName(), 0) + count);
            });
        }

        cargoCounts.forEach((name, count) -> {
            PieChart.Data slice = new PieChart.Data(name + " (" + count + ")", count);
            distributionChart.getData().add(slice);
        });

        chartContainer.getChildren().addAll(loadChart, activityChart, distributionChart);
    }

    private void createStructureCharts(NetworkAnalysisResult result) {
        chartContainer.getChildren().clear();

        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        ScatterChart<Number, Number> densityChart = new ScatterChart<>(xAxis, yAxis);
        densityChart.setTitle("Плотность сети");

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Узлы");

        series.getData().add(new XYChart.Data<>(result.getNodeCount(), result.getGraphDensity()));
        densityChart.getData().add(series);

        BarChart<String, Number> loadChart = createBarChart(
                "Нагрузка узлов",
                "Producer",
                "Нагрузка (%)"
        );

        XYChart.Series<String, Number> loadSeries = new XYChart.Series<>();
        loadSeries.setName("Нагрузка");

        result.getNodeLoad().forEach((nodeId, load) -> {
            loadSeries.getData().add(new XYChart.Data<>(nodeId, load * 100));
        });

        loadChart.getData().add(loadSeries);

        chartContainer.getChildren().addAll(densityChart, loadChart);
    }

    private BarChart<String, Number> createBarChart(String title, String xLabel, String yLabel) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        xAxis.setLabel(xLabel);
        yAxis.setLabel(yLabel);
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setPrefHeight(300);

        return chart;
    }

    private void exportReport() {
        try {
            if (lastPerformanceResult == null && lastAnalysisResult == null) {
                showError("Нет результатов для экспорта");
                return;
            }

            String fileName = "network_analysis_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

            try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
                if (lastPerformanceResult != null) {
                    writer.println("=== ОТЧЕТ ПО ПРОИЗВОДИТЕЛЬНОСТИ СЕТИ ===");
                    lastPerformanceResult.toMap().forEach((k, v) ->
                            writer.println(k + ": " + v));

                    if (lastPerformanceResult.getRecommendations() != null) {
                        writer.println("\nРекомендации:");
                        for (String rec : lastPerformanceResult.getRecommendations()) {
                            writer.println("• " + rec);
                        }
                    }
                }

                if (lastAnalysisResult != null) {
                    writer.println("\n=== СТРУКТУРНЫЙ АНАЛИЗ СЕТИ ===");
                    writer.println(lastAnalysisResult.toFormattedString());
                }
            }

            showInfo("Отчет сохранен в файл: " + fileName);

        } catch (IOException ex) {
            showError("Ошибка при экспорте: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}