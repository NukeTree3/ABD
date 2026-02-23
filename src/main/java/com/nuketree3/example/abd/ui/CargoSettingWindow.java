package com.nuketree3.example.abd.ui;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.enums.CargoStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


public class CargoSettingWindow {
    private int cargoIdCounter;
    private ListView<String> cargoList;
    private List<Cargo> cargos;
    private VBox editPanel;
    private Button addButton;

    private TextField nameField;
    private TextField speedField;
    private ColorPicker colorPicker;
    private TextField imgPathField;
    private Label editTitle;
    private Button saveButton;
    private Button deleteButton;
    private boolean isEditMode = false;
    private String currentEditingCargoName = null;

    public CargoSettingWindow(List<Cargo> cargos) {
        this.cargos = cargos;
        if (!cargos.isEmpty()) {
            cargoIdCounter = cargos.stream()
                    .mapToInt(Cargo::getId)
                    .max()
                    .orElse(0);
        }
    }

    public VBox createLeftPanel() {
        VBox leftPanel = new VBox();
        leftPanel.setSpacing(10);
        leftPanel.setPrefWidth(400);
        leftPanel.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-padding: 10; -fx-background-color: #f8f9fa;");

        Label listTitle = new Label("Список грузов");
        listTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2c3e50;");

        addButton = new Button("+ Новый груз");
        addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14; -fx-pref-width: 200; -fx-padding: 8;");
        addButton.setOnAction(e -> showAddCargoPanel());

        cargoList = new ListView<>();
        cargoList.setPrefHeight(400);
        cargoList.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-background-color: white;");
        cargoList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);

                    Cargo cargo = findCargoByName(item);
                    if (cargo != null && cargo.getColor() != null) {
                        Circle colorCircle = new Circle(6);
                        colorCircle.setFill(cargo.getColor());

                        HBox content = new HBox(10);
                        content.setAlignment(Pos.CENTER_LEFT);
                        content.getChildren().addAll(colorCircle, new Text(item));
                        setGraphic(content);
                    } else {
                        setText(item);
                    }
                }
            }
        });

        updateCargoList();

        cargoList.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        showEditCargoPanel(newValue);
                    }
                }
        );

        leftPanel.getChildren().addAll(listTitle, addButton, cargoList);
        return leftPanel;
    }

    public HBox setupContent() {
        HBox mainContent = new HBox();
        mainContent.setSpacing(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setStyle("-fx-background-color: #ecf0f1;");
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        VBox leftPanel = createLeftPanel();
        editPanel = createEditPanel();

        mainContent.getChildren().addAll(leftPanel, editPanel);
        return mainContent;
    }

    public VBox createEditPanel() {
        VBox editPanel = new VBox();
        editPanel.setSpacing(15);
        editPanel.setPrefWidth(350);
        editPanel.setMinWidth(350);
        editPanel.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-padding: 20; -fx-background-color: white;");
        editPanel.setAlignment(Pos.TOP_LEFT);
        editTitle = new Label("Новый груз");
        editTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 18; -fx-text-fill: #2c3e50;");

        VBox nameBox = new VBox(5);
        Label nameLabel = new Label("Название груза:");
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #34495e;");
        nameField = new TextField();
        nameField.setPrefWidth(300);
        nameField.setPromptText("Введите название");
        nameBox.getChildren().addAll(nameLabel, nameField);

        VBox speedBox = new VBox(5);
        Label speedLabel = new Label("Скорость перемещения:");
        speedLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #34495e;");
        speedField = new TextField();
        speedField.setPrefWidth(300);
        speedField.setPromptText("Например: 0.01");
        speedBox.getChildren().addAll(speedLabel, speedField);

        VBox colorBox = new VBox(5);
        Label colorLabel = new Label("Цвет отображения:");
        colorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #34495e;");
        colorPicker = new ColorPicker();
        colorPicker.setPrefWidth(300);
        colorPicker.setValue(Color.SILVER);
        colorBox.getChildren().addAll(colorLabel, colorPicker);

        VBox imgBox = new VBox(5);
        Label imgLabel = new Label("Путь к изображению (опционально):");
        imgLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #34495e;");
        imgPathField = new TextField();
        imgPathField.setPrefWidth(300);
        imgPathField.setPromptText("Например: /images/cargo.png");

        Button browseButton = new Button("Обзор...");
        browseButton.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-size: 11;");
        browseButton.setOnAction(e -> browseForImage());

        HBox imgPathBox = new HBox(10);
        imgPathBox.getChildren().addAll(imgPathField, browseButton);
        HBox.setHgrow(imgPathField, Priority.ALWAYS);

        imgBox.getChildren().addAll(imgLabel, imgPathBox);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        deleteButton = new Button("Удалить");
        deleteButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 100;");
        deleteButton.setOnAction(e -> deleteCargo());
        deleteButton.setVisible(false);

        saveButton = new Button("Сохранить");
        saveButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120;");
        saveButton.setOnAction(e -> saveCargo());

        buttonBox.getChildren().addAll(deleteButton, saveButton);

        editPanel.getChildren().addAll(editTitle, nameBox, speedBox, colorBox, imgBox, buttonBox);
        return editPanel;
    }

    private void browseForImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите изображение для груза");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            imgPathField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void updateCargoList() {
        ObservableList<String> items = FXCollections.observableArrayList(
                cargos.stream()
                        .map(Cargo::getName)
                        .collect(Collectors.toList())
        );
        cargoList.setItems(items);
    }

    private void showAddCargoPanel() {
        isEditMode = false;
        currentEditingCargoName = null;
        editTitle.setText("Новый груз");
        clearEditFields();
        editPanel.setVisible(true);
        deleteButton.setVisible(false);
        cargoList.getSelectionModel().clearSelection();
    }

    private void showEditCargoPanel(String cargoName) {
        isEditMode = true;
        currentEditingCargoName = cargoName;
        editTitle.setText("Редактирование: " + cargoName);
        loadCargoData(cargoName);
        editPanel.setVisible(true);
        deleteButton.setVisible(true);
    }

    private void clearEditFields() {
        nameField.clear();
        speedField.clear();
        colorPicker.setValue(Color.SILVER);
        imgPathField.clear();
    }

    private void loadCargoData(String cargoName) {
        Cargo cargo = findCargoByName(cargoName);
        if (cargo != null) {
            nameField.setText(cargo.getName());
            speedField.setText(String.valueOf(cargo.getSpeedOnConnector()));

            if (cargo.getColor() != null) {
                colorPicker.setValue(cargo.getColor());
            } else {
                colorPicker.setValue(Color.SILVER);
            }

            if (cargo.getImgPath() != null) {
                imgPathField.setText(cargo.getImgPath());
            } else {
                imgPathField.clear();
            }
        }
    }

    private void deleteCargo() {
        String selectedItem = cargoList.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Ошибка", "Выберите груз для удаления", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Подтверждение удаления");
        confirmAlert.setHeaderText("Удаление груза");
        confirmAlert.setContentText("Вы уверены, что хотите удалить груз '" + selectedItem + "'?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            cargos.removeIf(cargo -> cargo.getName().equals(selectedItem));
            updateCargoList();
            clearEditFields();
            editPanel.setVisible(false);
            showAlert("Успех", "Груз '" + selectedItem + "' удален", Alert.AlertType.INFORMATION);
        }
    }

    private void saveCargo() {
        String name = nameField.getText().trim();
        String speedText = speedField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Ошибка", "Введите название груза", Alert.AlertType.ERROR);
            return;
        }

        if (speedText.isEmpty()) {
            showAlert("Ошибка", "Введите скорость перемещения", Alert.AlertType.ERROR);
            return;
        }

        try {
            double speed = Double.parseDouble(speedText);
            if (speed <= 0) {
                showAlert("Ошибка", "Скорость должна быть положительным числом", Alert.AlertType.ERROR);
                return;
            }

            Color color = colorPicker.getValue();
            String imgPath = imgPathField.getText().trim();

            if (isEditMode && currentEditingCargoName != null) {
                Cargo existingCargo = findCargoByName(currentEditingCargoName);
                if (existingCargo != null) {
                    if (!name.equals(currentEditingCargoName) && findCargoByName(name) != null) {
                        showAlert("Ошибка", "Груз с именем '" + name + "' уже существует", Alert.AlertType.ERROR);
                        return;
                    }

                    existingCargo.setName(name);
                    existingCargo.setSpeedOnConnector(speed);
                    existingCargo.setColor(color);
                    existingCargo.setImgPath(imgPath.isEmpty() ? null : imgPath);

                    updateCargoList();
                    showAlert("Успех", "Груз '" + name + "' обновлен", Alert.AlertType.INFORMATION);
                }
            } else {
                if (findCargoByName(name) != null) {
                    showAlert("Ошибка", "Груз с именем '" + name + "' уже существует", Alert.AlertType.ERROR);
                    return;
                }

                Cargo newCargo = new Cargo();
                newCargo.setId(++cargoIdCounter);
                newCargo.setName(name);
                newCargo.setSpeedOnConnector(speed);
                newCargo.setColor(color);
                newCargo.setImgPath(imgPath.isEmpty() ? null : imgPath);
                newCargo.setStatus(CargoStatus.WAITING);

                cargos.add(newCargo);
                updateCargoList();

                cargoList.getSelectionModel().select(name);

                showAlert("Успех", "Груз '" + name + "' создан", Alert.AlertType.INFORMATION);
            }

        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Введите корректное число для скорости", Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось сохранить груз: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private Cargo findCargoByName(String name) {
        return cargos.stream()
                .filter(cargo -> cargo.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    public void refreshCargoList() {
        updateCargoList();
    }

    public List<Cargo> getCargos() {
        return cargos;
    }

    public void setCargos(List<Cargo> cargos) {
        this.cargos = cargos;
        updateCargoList();
    }

    public void selectCargo(String cargoName) {
        cargoList.getSelectionModel().select(cargoName);
    }

    public void clearSelection() {
        cargoList.getSelectionModel().clearSelection();
        editPanel.setVisible(false);
    }
}