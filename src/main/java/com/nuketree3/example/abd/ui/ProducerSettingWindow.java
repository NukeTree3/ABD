package com.nuketree3.example.abd.ui;

import com.nuketree3.example.abd.domain.ModeChanger;
import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.domain.producer.ProducerThread;
import com.nuketree3.example.abd.enums.Mode;
import com.nuketree3.example.abd.view.producer.ProducerVisualManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ProducerSettingWindow extends VBox {
    private double xOffset = 0;
    private double yOffset = 0;
    @Getter
    private ModeChanger mode;

    private TextField idField;
    private TextField nameField;
    private Producer currentProducer;
    private HBox titleBar;
    @Setter
    private List<Recipe> recipes;
    @Setter
    private ProducerVisualManager producerVisualManager;

    public ProducerSettingWindow(double width, double height, ModeChanger mode, Pane canvas) {
        setupDraggable();
        setupStyle(width, height);
        this.mode = mode;
        canvas.getChildren().add(this);
    }

    private void setupStyle(double width, double height) {
        this.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");
        this.setPrefSize(width, height);
        this.setMinSize(width, height);
        this.setMaxSize(width, height);
        this.setVisible(false);
    }

    private void setupDraggable() {
        titleBar = new HBox();
        titleBar.setStyle("-fx-background-color: #2C3E50; -fx-padding: 10; -fx-border-radius: 5 5 0 0;");
        titleBar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Настройки Producer");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");

        Button closeButton = new Button("×");
        closeButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16; -fx-min-width: 30; -fx-min-height: 30;");
        closeButton.setOnAction(e -> closeWindow());

        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        titleBar.getChildren().addAll(titleLabel, closeButton);

        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        titleBar.setOnMouseDragged(event -> {
            this.setLayoutX(this.getLayoutX() + event.getSceneX() - xOffset);
            this.setLayoutY(this.getLayoutY() + event.getSceneY() - yOffset);
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        this.getChildren().add(titleBar);
    }

    public void addContent(Producer producer) {
        Node savedTitleBar = this.getChildren().get(0);

        this.getChildren().clear();
        this.getChildren().add(savedTitleBar);

        this.currentProducer = producer;

        VBox contentBox = new VBox();
        contentBox.setSpacing(15);
        contentBox.setPadding(new Insets(15));
        contentBox.setStyle("-fx-background-color: white;");

        Label infoLabel = new Label("Основная информация");
        infoLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2C3E50;");

        VBox idBox = createLabeledTextField("ID:", producer.getId());
        idField = (TextField) idBox.getChildren().get(1);
        idField.setEditable(false);
        idField.setStyle("-fx-background-color: #f0f0f0;");

        VBox nameBox = createLabeledTextField("Название:", producer.getName());
        nameField = (TextField) nameBox.getChildren().get(1);

        ChoiceBox<String> choiceBox = new ChoiceBox<>(FXCollections.observableArrayList(
                recipes.stream()
                        .map(Recipe::getName)
                        .collect(Collectors.toList())));

        Label inputLabel = new Label("Входные ресурсы");
        inputLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2C3E50;");

        VBox inputSection = createResourceSection(
                producer.getCargoStorageInput(),
                "Входные ресурсы пусты"
        );

        HBox inputButtons = createResourceButtons(
                "input",
                () -> clearResourceSection(producer.getCargoStorageInput(), "input")
        );

        Label outputLabel = new Label("Выходные ресурсы");
        outputLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2C3E50;");

        VBox outputSection = createResourceSection(
                producer.getCargoStorageOutput(),
                "Выходные ресурсы пусты"
        );

        HBox outputButtons = createResourceButtons(
                "output",
                () -> clearResourceSection(producer.getCargoStorageOutput(), "output")
        );

        HBox actionButtons = createActionButtons(producer);

        contentBox.getChildren().addAll(
                infoLabel, idBox, nameBox, choiceBox,
                new Separator(),
                inputLabel, inputSection, inputButtons,
                new Separator(),
                outputLabel, outputSection, outputButtons,
                new Separator(),
                actionButtons
        );

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        scrollPane.setPrefHeight(this.getPrefHeight() - 50);

        this.getChildren().add(scrollPane);
    }

    private VBox createLabeledTextField(String labelText, String initialValue) {
        VBox box = new VBox(5);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 12; -fx-text-fill: #34495E;");

        TextField textField = new TextField(initialValue);
        textField.setStyle("-fx-font-size: 13; -fx-padding: 5; -fx-background-radius: 3;");
        textField.setPrefHeight(30);

        box.getChildren().addAll(label, textField);
        return box;
    }

    private VBox createResourceSection(ConcurrentHashMap<Cargo, Integer> resources, String emptyMessage) {
        VBox section = new VBox(8);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 4;");

        if (resources.isEmpty()) {
            Label emptyLabel = new Label(emptyMessage);
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #6c757d; -fx-font-size: 12;");
            section.getChildren().add(emptyLabel);
        } else {
            for (Cargo cargo : resources.keySet()) {
                Integer count = resources.get(cargo);
                if (count != null) {
                    HBox resourceRow = createResourceRow(cargo, count);
                    section.getChildren().add(resourceRow);
                }
            }
        }

        return section;
    }

    private HBox createResourceRow(Cargo cargo, int count) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(5));

        Label iconLabel = new Label("📦");
        iconLabel.setStyle("-fx-font-size: 14;");

        Label nameLabel = new Label(cargo.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #2C3E50;");

        Label countLabel = new Label("× " + count);
        countLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #27AE60; -fx-font-weight: bold;");

        Label speedLabel = new Label("(скорость: " + cargo.getSpeedOnConnector() + ")");
        speedLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #7F8C8D;");

        HBox infoBox = new HBox(5);
        infoBox.getChildren().addAll(nameLabel, countLabel, speedLabel);

        HBox.setHgrow(infoBox, Priority.ALWAYS);
        row.getChildren().addAll(iconLabel, infoBox);

        return row;
    }

    private HBox createResourceButtons(String type, Runnable clearAction) {
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button clearButton = new Button("🗑️ Очистить");
        clearButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11; -fx-padding: 5 10;");
        clearButton.setOnAction(e -> clearAction.run());

        buttonBox.getChildren().addAll(clearButton);
        return buttonBox;
    }

    private HBox createActionButtons(Producer producer) {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button deleteProducerButton = new Button("Удалить");
        deleteProducerButton.setStyle("-fx-background-color: #E74C3C;");
        deleteProducerButton.setOnAction(e -> {
            System.out.println("1");
            producerVisualManager.deleteProducerVisual(producer);
            System.out.println("2");
        });

        Button cancelButton = new Button("Отмена");
        cancelButton.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12; -fx-padding: 8 20;");
        cancelButton.setOnAction(e -> closeWindow());

        Button saveButton = new Button("Сохранить изменения");
        saveButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12; -fx-padding: 8 20;");
        saveButton.setOnAction(e -> saveChanges(producer));

        buttonBox.getChildren().addAll(deleteProducerButton, cancelButton, saveButton);
        return buttonBox;
    }


    private void clearResourceSection(ConcurrentHashMap<Cargo, Integer> resources, String type) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение очистки");
        alert.setHeaderText("Очистка " + (type.equals("input") ? "входных" : "выходных") + " ресурсов");
        alert.setContentText("Вы уверены, что хотите очистить все ресурсы?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            resources.clear();
            // Обновляем отображение
            addContent(currentProducer);
        }
    }

    private void saveChanges(Producer producer) {
        try {
            if (nameField != null && !nameField.getText().trim().isEmpty()) {
                producer.setName(nameField.getText().trim());
            }

            System.out.println("Изменения сохранены для Producer: " + producer.getId());

            showSuccessAlert("Изменения успешно сохранены!");

            closeWindow();

        } catch (Exception e) {
            showErrorAlert("Ошибка при сохранении: " + e.getMessage());
        }
    }

    private void closeWindow() {
        this.setVisible(false);
        if (mode != null) {
            mode.setMode(Mode.Moving);
        }
    }

    private void showSuccessAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Успешно");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showErrorAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    public void showAt(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
        this.setVisible(true);
        this.toFront();
    }
}