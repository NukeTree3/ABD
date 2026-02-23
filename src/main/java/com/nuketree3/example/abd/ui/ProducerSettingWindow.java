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
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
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
    private ChoiceBox<String> recipeChoiceBox;
    private Producer currentProducer;
    private HBox titleBar;
    @Setter
    private List<Recipe> recipes;
    @Setter
    private List<Cargo> cargos;
    @Setter
    private ProducerVisualManager producerVisualManager;

    private VBox inputResourcesSection;
    private VBox outputResourcesSection;
    private Button addInputResourceBtn;
    private Button addOutputResourceBtn;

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

        VBox recipeBox = new VBox(5);
        Label recipeLabel = new Label("Рецепт:");
        recipeLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #34495E;");

        recipeChoiceBox = new ChoiceBox<>(FXCollections.observableArrayList(
                recipes.stream()
                        .map(Recipe::getName)
                        .collect(Collectors.toList())));
        recipeChoiceBox.setPrefWidth(200);

        if (producer.getRecipes() != null) {
            recipeChoiceBox.setValue(producer.getRecipes().getName());
        }

        recipeChoiceBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                Recipe selectedRecipe = recipes.stream()
                        .filter(r -> r.getName().equals(newVal))
                        .findFirst()
                        .orElse(null);
                if (selectedRecipe != null) {
                    producer.setRecipes(selectedRecipe);
                    loadResourcesFromRecipe(selectedRecipe);
                }
            }
        });

        recipeBox.getChildren().addAll(recipeLabel, recipeChoiceBox);

        Label inputLabel = new Label("Входные ресурсы");
        inputLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2C3E50;");

        addInputResourceBtn = new Button("+ Добавить ресурс");
        addInputResourceBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11;");
        addInputResourceBtn.setOnAction(e -> showAddResourceDialog(true));

        inputResourcesSection = createEditableResourceSection(
                producer.getCargoStorageInput(),
                "Входные ресурсы пусты"
        );

        HBox inputButtons = createResourceButtons(
                "input",
                () -> clearResourceSection(producer.getCargoStorageInput(), "input")
        );

        Label outputLabel = new Label("Выходные ресурсы");
        outputLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2C3E50;");

        addOutputResourceBtn = new Button("+ Добавить ресурс");
        addOutputResourceBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11;");
        addOutputResourceBtn.setOnAction(e -> showAddResourceDialog(false));

        outputResourcesSection = createEditableResourceSection(
                producer.getCargoStorageOutput(),
                "Выходные ресурсы пусты"
        );

        HBox outputButtons = createResourceButtons(
                "output",
                () -> clearResourceSection(producer.getCargoStorageOutput(), "output")
        );

        HBox actionButtons = createActionButtons(producer);

        contentBox.getChildren().addAll(
                infoLabel, idBox, nameBox, recipeBox,
                new Separator(),
                inputLabel, addInputResourceBtn, inputResourcesSection, inputButtons,
                new Separator(),
                outputLabel, addOutputResourceBtn, outputResourcesSection, outputButtons,
                new Separator(),
                actionButtons
        );

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        scrollPane.setPrefHeight(this.getPrefHeight() - 50);

        this.getChildren().add(scrollPane);
    }

    private void showAddResourceDialog(boolean isInput) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(isInput ? "Добавить входной ресурс" : "Добавить выходной ресурс");

        VBox dialogContent = new VBox(10);
        dialogContent.setPadding(new Insets(15));
        dialogContent.setPrefWidth(300);

        Label cargoLabel = new Label("Выберите груз:");
        ChoiceBox<String> cargoChoice = new ChoiceBox<>();
        cargoChoice.getItems().addAll(cargos.stream()
                .map(Cargo::getName)
                .collect(Collectors.toList()));
        cargoChoice.setPrefWidth(200);

        Label countLabel = new Label("Количество:");
        TextField countField = new TextField();
        countField.setPrefWidth(200);
        countField.setText("1");

        HBox buttonBox = new HBox(10);
        Button addButton = new Button("Добавить");
        addButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        Button cancelButton = new Button("Отмена");
        cancelButton.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white;");

        addButton.setOnAction(e -> {
            String selectedCargoName = cargoChoice.getValue();
            String countText = countField.getText();

            if (selectedCargoName != null && !selectedCargoName.isEmpty() &&
                    countText != null && !countText.isEmpty()) {
                try {
                    int count = Integer.parseInt(countText);
                    if (count > 0) {
                        Cargo selectedCargo = cargos.stream()
                                .filter(c -> c.getName().equals(selectedCargoName))
                                .findFirst()
                                .orElse(null);

                        if (selectedCargo != null) {
                            if (isInput) {
                                currentProducer.getCargoStorageInput().merge(selectedCargo, count, Integer::sum);
                            } else {
                                currentProducer.getCargoStorageOutput().merge(selectedCargo, count, Integer::sum);
                            }
                            refreshResourceSections();
                            dialog.close();
                        }
                    }
                } catch (NumberFormatException ex) {
                    showErrorAlert("Введите корректное число!");
                }
            } else {
                showErrorAlert("Заполните все поля!");
            }
        });

        cancelButton.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(addButton, cancelButton);

        dialogContent.getChildren().addAll(
                cargoLabel, cargoChoice,
                countLabel, countField,
                buttonBox
        );

        Scene dialogScene = new Scene(dialogContent);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }

    private void loadResourcesFromRecipe(Recipe recipe) {
        currentProducer.getCargoStorageInput().clear();
        currentProducer.getCargoStorageOutput().clear();

        if (recipe.getInput() != null) {
            for (Map.Entry<Cargo, Integer> entry : recipe.getInput().entrySet()) {
                currentProducer.getCargoStorageInput().put(entry.getKey(), entry.getValue());
            }
        }

        if (recipe.getOutput() != null) {
            for (Map.Entry<Cargo, Integer> entry : recipe.getOutput().entrySet()) {
                currentProducer.getCargoStorageOutput().put(entry.getKey(), entry.getValue());
            }
        }

        refreshResourceSections();
    }

    private void refreshResourceSections() {
        inputResourcesSection.getChildren().clear();
        outputResourcesSection.getChildren().clear();

        if (currentProducer.getCargoStorageInput().isEmpty()) {
            Label emptyLabel = new Label("Входные ресурсы пусты");
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #6c757d; -fx-font-size: 12;");
            inputResourcesSection.getChildren().add(emptyLabel);
        } else {
            for (Cargo cargo : currentProducer.getCargoStorageInput().keySet()) {
                Integer count = currentProducer.getCargoStorageInput().get(cargo);
                if (count != null) {
                    HBox resourceRow = createEditableResourceRow(cargo, count, true);
                    inputResourcesSection.getChildren().add(resourceRow);
                }
            }
        }

        if (currentProducer.getCargoStorageOutput().isEmpty()) {
            Label emptyLabel = new Label("Выходные ресурсы пусты");
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #6c757d; -fx-font-size: 12;");
            outputResourcesSection.getChildren().add(emptyLabel);
        } else {
            for (Cargo cargo : currentProducer.getCargoStorageOutput().keySet()) {
                Integer count = currentProducer.getCargoStorageOutput().get(cargo);
                if (count != null) {
                    HBox resourceRow = createEditableResourceRow(cargo, count, false);
                    outputResourcesSection.getChildren().add(resourceRow);
                }
            }
        }
    }

    private VBox createEditableResourceSection(ConcurrentHashMap<Cargo, Integer> resources, String emptyMessage) {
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
                    HBox resourceRow = createEditableResourceRow(cargo, count, resources == currentProducer.getCargoStorageInput());
                    section.getChildren().add(resourceRow);
                }
            }
        }

        return section;
    }

    private HBox createEditableResourceRow(Cargo cargo, int count, boolean isInput) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(5));
        row.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1; -fx-border-radius: 3;");
        row.setSpacing(10);

        Label iconLabel = new Label("📦");
        iconLabel.setStyle("-fx-font-size: 14;");

        VBox infoBox = new VBox(2);
        Label nameLabel = new Label(cargo.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #2C3E50;");

        Label speedLabel = new Label("Скорость: " + cargo.getSpeedOnConnector());
        speedLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #7F8C8D;");

        infoBox.getChildren().addAll(nameLabel, speedLabel);

        TextField countField = new TextField(String.valueOf(count));
        countField.setPrefWidth(60);
        countField.setStyle("-fx-font-size: 12;");

        Button saveBtn = new Button("✓");
        saveBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-size: 10; -fx-min-width: 25; -fx-min-height: 25;");
        saveBtn.setOnAction(e -> {
            try {
                int newCount = Integer.parseInt(countField.getText());
                if (newCount > 0) {
                    if (isInput) {
                        currentProducer.getCargoStorageInput().put(cargo, newCount);
                    } else {
                        currentProducer.getCargoStorageOutput().put(cargo, newCount);
                    }
                    showSuccessAlert("Количество обновлено!");
                } else if (newCount == 0) {
                    if (isInput) {
                        currentProducer.getCargoStorageInput().remove(cargo);
                    } else {
                        currentProducer.getCargoStorageOutput().remove(cargo);
                    }
                    refreshResourceSections();
                    showSuccessAlert("Ресурс удален!");
                }
            } catch (NumberFormatException ex) {
                showErrorAlert("Введите корректное число!");
            }
        });

        Button deleteBtn = new Button("×");
        deleteBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-size: 10; -fx-min-width: 25; -fx-min-height: 25;");
        deleteBtn.setOnAction(e -> {
            if (isInput) {
                currentProducer.getCargoStorageInput().remove(cargo);
            } else {
                currentProducer.getCargoStorageOutput().remove(cargo);
            }
            refreshResourceSections();
            showSuccessAlert("Ресурс удален!");
        });

        HBox buttonBox = new HBox(5, saveBtn, deleteBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(infoBox, Priority.ALWAYS);
        HBox.setHgrow(buttonBox, Priority.NEVER);

        row.getChildren().addAll(iconLabel, infoBox, countField, buttonBox);

        return row;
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

        Button clearButton = new Button("🗑️ Очистить все");
        clearButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11; -fx-padding: 5 10;");
        clearButton.setOnAction(e -> clearAction.run());

        buttonBox.getChildren().addAll(clearButton);
        return buttonBox;
    }

    private HBox createActionButtons(Producer producer) {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        Button deleteProducerButton = new Button("Удалить Producer");
        deleteProducerButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
        deleteProducerButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удаление Producer");
            alert.setContentText("Вы уверены, что хотите удалить этого Producer?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                producerVisualManager.deleteProducerVisual(producer);
                closeWindow();
            }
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
            refreshResourceSections();
        }
    }

    private void saveChanges(Producer producer) {
        try {
            if (nameField != null && !nameField.getText().trim().isEmpty()) {
                producer.setName(nameField.getText().trim());
            }
            if (recipeChoiceBox.getValue() != null) {
                Recipe selectedRecipe = recipes.stream()
                        .filter(r -> r.getName().equals(recipeChoiceBox.getValue()))
                        .findFirst()
                        .orElse(null);
                if (selectedRecipe != null) {
                    producer.setRecipes(selectedRecipe);
                }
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