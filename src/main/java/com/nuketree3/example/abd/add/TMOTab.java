package com.nuketree3.example.abd.add;

import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.view.connector.ConnectorVisualManager;
import com.nuketree3.example.abd.view.producer.ProducerVisualManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TMOTab extends Tab {

    private final TextArea resultArea = new TextArea();
    private final Button analyzeCapacityBtn = new Button("Анализ пропускной способности");
    private final Button analyzeSpeedBtn = new Button("Оптимизация скорости");
    private final Button exportTxtBtn = new Button("Экспорт в TXT");
    private final Button exportExcelBtn = new Button("Экспорт в Excel");

    private TMOAnalysisResult lastResult;

    private final ConnectorVisualManager connectorManager;
    private final ProducerVisualManager producerManager;
    private final ComboBox<Connector> connectorComboBox;
    private final ComboBox<Producer> producerComboBox;

    public TMOTab(ConnectorVisualManager connectorManager,
                  ProducerVisualManager producerManager) {
        this.connectorManager = connectorManager;
        this.producerManager = producerManager;

        connectorComboBox = new ComboBox<>(connectorManager.getObservableConnectors());
        producerComboBox = new ComboBox<>(producerManager.getObservableProducers());

        setupComboBoxes();

        setText("ТМО Анализ");
        setClosable(false);
        createContent();

        setOnSelectionChanged(event -> {
            if (isSelected()) {
                refreshComboBoxes();
            }
        });
    }

    private void createContent() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        GridPane selectionPane = new GridPane();
        selectionPane.setHgap(10);
        selectionPane.setVgap(10);
        selectionPane.setPadding(new Insets(10));
        selectionPane.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd;");

        selectionPane.add(new Label("Выберите коннектор:"), 0, 0);
        selectionPane.add(connectorComboBox, 1, 0);
        selectionPane.add(new Label("Выберите производителя:"), 0, 1);
        selectionPane.add(producerComboBox, 1, 1);

        VBox tasksBox = new VBox(10);
        tasksBox.setPadding(new Insets(10));
        tasksBox.setStyle("-fx-background-color: #e8f4f8; -fx-border-color: #b3d9ff;");

        Label tasksLabel = new Label("Задачи ТМО:");
        tasksLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        VBox task1Box = createTaskBox(
                "Определение необходимой пропускной способности",
                "Анализирует текущую загрузку коннектора и рекомендует оптимальную вместимость",
                analyzeCapacityBtn
        );

        VBox task2Box = createTaskBox(
                "Оптимизация скорости движения грузов",
                "Находит оптимальную скорость движения для минимизации общих затрат",
                analyzeSpeedBtn
        );

        tasksBox.getChildren().addAll(tasksLabel, task1Box, task2Box);

        VBox resultBox = new VBox(10);
        resultBox.setPadding(new Insets(10));

        Label resultLabel = new Label("Результаты анализа:");
        resultLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        HBox exportBox = new HBox(10);
        exportBox.getChildren().addAll(exportTxtBtn, exportExcelBtn);
        exportTxtBtn.setDisable(true);
        exportExcelBtn.setDisable(true);

        resultBox.getChildren().addAll(resultLabel, resultArea, exportBox);

        root.getChildren().addAll(selectionPane, tasksBox, resultBox);
        setContent(root);

        setupEventHandlers();
    }

    private void refreshComboBoxes() {
        Connector selectedConnector = connectorComboBox.getValue();
        Producer selectedProducer = producerComboBox.getValue();

        connectorComboBox.getItems().setAll(connectorManager.getConnectors());
        producerComboBox.getItems().setAll(producerManager.getProducers());

        if (selectedConnector != null &&
                connectorManager.getConnectors().contains(selectedConnector)) {
            connectorComboBox.setValue(selectedConnector);
        }

        if (selectedProducer != null &&
                producerManager.getProducers().contains(selectedProducer)) {
            producerComboBox.setValue(selectedProducer);
        }
    }

    private void setupComboBoxes() {
        connectorComboBox.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Connector connector, boolean empty) {
                super.updateItem(connector, empty);
                if (empty || connector == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5);
                    Label name = new Label("Коннектор #" + connector.hashCode());
                    Label capacity = new Label("(емкость: " + connector.getConcurrentCapacity() + ")");
                    capacity.setStyle("-fx-text-fill: gray; -fx-font-size: 10;");
                    hbox.getChildren().addAll(name, capacity);
                    setGraphic(hbox);
                }
            }
        });

        connectorComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Connector connector, boolean empty) {
                super.updateItem(connector, empty);
                if (empty || connector == null) {
                    setText("Выберите коннектор");
                } else {
                    setText("Коннектор #" + connector.hashCode());
                }
            }
        });

        producerComboBox.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Producer producer, boolean empty) {
                super.updateItem(producer, empty);
                if (empty || producer == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5);
                    Label name = new Label(producer.getName());
                    Label id = new Label("(ID: " + producer.getId() + ")");
                    id.setStyle("-fx-text-fill: gray; -fx-font-size: 10;");
                    hbox.getChildren().addAll(name, id);
                    setGraphic(hbox);
                }
            }
        });
    }

    private VBox createTaskBox(String title, String description, Button actionButton) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: white; -fx-border-color: #ccc; -fx-border-radius: 5;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12;");
        descLabel.setWrapText(true);

        box.getChildren().addAll(titleLabel, descLabel, actionButton);
        return box;
    }

    private void setupEventHandlers() {
        analyzeCapacityBtn.setOnAction(e -> analyzeCapacity());
        analyzeSpeedBtn.setOnAction(e -> analyzeSpeed());

        exportTxtBtn.setOnAction(e -> exportResult("txt"));
        exportExcelBtn.setOnAction(e -> exportResult("excel"));

        connectorComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean enabled = newVal != null;
            analyzeCapacityBtn.setDisable(!enabled);
            analyzeSpeedBtn.setDisable(!enabled);
        });
    }

    private void analyzeCapacity() {
        Connector connector = connectorComboBox.getValue();
        Producer producer = producerComboBox.getValue();

        if (connector == null) {
            showError("Выберите коннектор для анализа");
            return;
        }

        try {
            double arrivalRate = calculateArrivalRate(producer);
            double serviceRate = 1.0 / calculateAverageTravelTime(connector);
            int currentCapacity = connector.getConcurrentCapacity();
            double targetBlockingProb = 0.05;

            CapacityOptimizationResult capacityResult =
                    TMOCalculators.calculateOptimalCapacity(
                            arrivalRate, serviceRate, currentCapacity, targetBlockingProb);

            lastResult = new TMOAnalysisResult();
            lastResult.setAnalysisType("Оптимизация пропускной способности");
            lastResult.setTimestamp(java.time.LocalDateTime.now());

            Map<String, Object> params = new HashMap<>();
            params.put("Коннектор", connector.hashCode());
            params.put("Текущая вместимость", currentCapacity);
            params.put("Интенсивность поступления (λ)", String.format("%.3f", arrivalRate));
            params.put("Интенсивность обслуживания (μ)", String.format("%.3f", serviceRate));
            params.put("Целевая вероятность отказа", String.format("%.1f%%", targetBlockingProb * 100));
            lastResult.setParameters(params);

            lastResult.setResults(capacityResult.toMap());

            List<String> recommendations = new ArrayList<>();
            if (capacityResult.getRecommendedCapacity() > currentCapacity) {
                recommendations.add(String.format(
                        "Увеличить вместимость коннектора с %d до %d",
                        currentCapacity, capacityResult.getRecommendedCapacity()));
                recommendations.add(String.format(
                        "Это снизит вероятность отказа с %.1f%% до %.1f%%",
                        capacityResult.getCurrentBlockingProbability() * 100,
                        targetBlockingProb * 100));
            } else {
                recommendations.add("Текущая вместимость оптимальна");
                recommendations.add(String.format(
                        "Вероятность отказа составляет %.1f%% (целевое значение: %.1f%%)",
                        capacityResult.getCurrentBlockingProbability() * 100,
                        targetBlockingProb * 100));
            }

            if (arrivalRate > serviceRate) {
                recommendations.add("ВНИМАНИЕ: Интенсивность поступления превышает интенсивность обслуживания!");
                recommendations.add("Рассмотрите возможность увеличения скорости движения или добавления параллельного коннектора");
            }

            lastResult.setRecommendations(recommendations);

            resultArea.setText(lastResult.toFormattedString());

            exportTxtBtn.setDisable(false);
            exportExcelBtn.setDisable(false);

        } catch (Exception ex) {
            showError("Ошибка при анализе: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void analyzeSpeed() {
        Connector connector = connectorComboBox.getValue();
        Producer producer = producerComboBox.getValue();

        if (connector == null || producer == null) {
            showError("Выберите коннектор и производителя для анализа");
            return;
        }

        try {
            double costPerSpeedUnit = 100.0;
            double penaltyPerDelayUnit = 50.0;
            int simulationSteps = 1000;

            SpeedOptimizationResult speedResult =
                    TMOCalculators.calculateOptimalSpeed(
                            connector, producer, costPerSpeedUnit, penaltyPerDelayUnit, simulationSteps);

            lastResult = new TMOAnalysisResult();
            lastResult.setAnalysisType("Оптимизация скорости движения");
            lastResult.setTimestamp(java.time.LocalDateTime.now());

            Map<String, Object> params = new HashMap<>();
            params.put("Коннектор", connector.hashCode());
            params.put("Производитель", producer.getName());
            params.put("Текущая скорость", String.format("%.3f", connector.getMovementSpeed()));
            params.put("Стоимость скорости", costPerSpeedUnit);
            params.put("Штраф за задержку", penaltyPerDelayUnit);
            lastResult.setParameters(params);

            lastResult.setResults(speedResult.toMap());

            List<String> recommendations = new ArrayList<>();

            if (speedResult.getCostReductionPercentage() > 0) {
                recommendations.add(String.format(
                        "Рекомендуется изменить скорость с %.3f до %.3f",
                        speedResult.getCurrentSpeed(), speedResult.getOptimalSpeed()));
                recommendations.add(String.format(
                        "Это снизит затраты на %.1f%%",
                        speedResult.getCostReductionPercentage()));

                if (speedResult.getOptimalSpeed() > speedResult.getCurrentSpeed()) {
                    recommendations.add("Увеличение скорости улучшит пропускную способность");
                } else {
                    recommendations.add("Уменьшение скорости снизит операционные расходы");
                }
            } else {
                recommendations.add("Текущая скорость близка к оптимальной");
                recommendations.add("Значительного улучшения не предвидится");
            }

            double utilization = calculateConnectorUtilization(connector);
            if (utilization > 0.8) {
                recommendations.add("ВНИМАНИЕ: Коннектор перегружен (загрузка " +
                        String.format("%.0f%%", utilization * 100) + ")");
                recommendations.add("Рассмотрите возможность добавления параллельного коннектора");
            }

            lastResult.setRecommendations(recommendations);

            resultArea.setText(lastResult.toFormattedString());
            exportTxtBtn.setDisable(false);
            exportExcelBtn.setDisable(false);

        } catch (Exception ex) {
            showError("Ошибка при анализе скорости: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void exportResult(String format) {
        if (lastResult == null) {
            showError("Нет результатов для экспорта");
            return;
        }

        try {
            String fileName = TMOExporter.generateFileName("tmo_analysis");
            String filePath;

            if ("txt".equalsIgnoreCase(format)) {
                filePath = fileName + ".txt";
                TMOExporter.exportToTxt(lastResult, filePath);
                showInfo("Результаты экспортированы в " + filePath);
            } else if ("excel".equalsIgnoreCase(format)) {
                filePath = fileName + ".xlsx";
                TMOExporter.exportToExcel(lastResult, filePath);
                showInfo("Результаты экспортированы в " + filePath);
            }
        } catch (IOException ex) {
            showError("Ошибка при экспорте: " + ex.getMessage());
        }
    }

    private double calculateArrivalRate(Producer producer) {
        if (producer == null) {
            return 1.0;
        }

        int totalCargos = producer.getCargoStorageOutput().values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        return totalCargos / 100.0;
    }

    private double calculateAverageTravelTime(Connector connector) {
        if (!connector.getCargosPositions().isEmpty()) {
            return connector.getCargosPositions().stream()
                    .mapToDouble(c -> 1.0 / c.getSpeedOnConnector())
                    .average()
                    .orElse(1.0 / 0.5);
        }
        return 1.0 / 0.5;
    }

    private double calculateConnectorUtilization(Connector connector) {
        return (double) connector.getCargosPositions().size()
                / connector.getConcurrentCapacity();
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