package com.nuketree3.example.abd.ui;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.stream.Collectors;

public class CargoSettingWindow {
    private int cargoIdCounter;
    private ListView<String> cargoList;
    private List<Cargo> cargos;
    private VBox editPanel;
    private Button addButton;

    public CargoSettingWindow(List<Cargo> cargos) {
        this.cargos = cargos;
    }

    public VBox createLeftPanel() {
        VBox leftPanel = new VBox();
        leftPanel.setSpacing(10);
        leftPanel.setPrefWidth(200);
        leftPanel.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-padding: 10;");

        Label listTitle = new Label("Список");
        listTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        addButton = new Button("+");
        addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16; -fx-pref-width: 100;");
        addButton.setOnAction(e -> showAddCargoPanel());

        cargoList = new ListView<>();
        cargoList.setPrefHeight(300);
        cargoList.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1;");

        ObservableList<String> items = FXCollections.observableArrayList(cargos.stream().map(Cargo::getName).collect(Collectors.toList()));
        cargoList.setItems(items);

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
        mainContent.setSpacing(10);
        mainContent.setPadding(new Insets(10));
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        VBox leftPanel = createLeftPanel();

        editPanel = createEditPanel();

        mainContent.getChildren().addAll(leftPanel, editPanel);

        editPanel.setVisible(false);
        return mainContent;
    }

    public VBox createEditPanel() {
        VBox editPanel = new VBox();
        editPanel.setSpacing(15);
        editPanel.setPrefWidth(250);
        editPanel.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-padding: 15;");
        editPanel.setAlignment(Pos.TOP_LEFT);

        Label editTitle = new Label("Редактирование груза");
        editTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");

        VBox nameBox = new VBox(5);
        Label nameLabel = new Label("Имя:");
        TextField nameField = new TextField();
        nameField.setPrefWidth(200);
        nameBox.getChildren().addAll(nameLabel, nameField);

        VBox param1Box = new VBox(5);
        Label param1Label = new Label("Скорость");
        TextField speedField = new TextField();
        speedField.setPrefWidth(200);
        param1Box.getChildren().addAll(param1Label, speedField);

        VBox param2Box = new VBox(5);
        Label param2Label = new Label("Цвет");
        TextField colorField = new TextField();
        colorField.setPrefWidth(200);
        param2Box.getChildren().addAll(param2Label, colorField);

        VBox param3Box = new VBox(5);
        Label param3Label = new Label("Изображение");
        TextField imgField = new TextField();
        imgField.setPrefWidth(200);
        param3Box.getChildren().addAll(param3Label, imgField);

        Button saveButton = new Button("Сохранить");
        saveButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120;");
        saveButton.setOnAction(e -> saveCargo(nameField.getText(), speedField.getText(), colorField.getText(), imgField.getText()));

        Button deleteButton = new Button("Удалить");
        deleteButton.setStyle("-fx-background-color: #E74C3C;");
        deleteButton.setOnAction(e->{
            deleteCargo();
        });

        editPanel.getChildren().addAll(editTitle, nameBox, param1Box, param2Box, param3Box,deleteButton, saveButton);

        editPanel.setVisible(false);

        return editPanel;
    }

    private void deleteCargo() {
        String selectedItem = cargoList.getSelectionModel().getSelectedItem();
        for (Cargo cargo : cargos) {
            if (cargo.getName().equals(selectedItem)) {
                cargos.remove(cargo);
                cargoList.getItems().remove(selectedItem);
                break;
            }
        }
    }

    private void showAddCargoPanel() {
        editPanel.setVisible(true);
        cargoList.getSelectionModel().clearSelection();
        clearEditFields();

//        Label title = (Label) ((VBox) editPanel.getChildren().get(0)).getChildren().get(0);
//        title.setText("Добавление груза");
    }

    private void showEditCargoPanel(String cargoName) {
        editPanel.setVisible(true);

//        Label title = (Label) ((VBox) editPanel.getChildren().get(0)).getChildren().get(0);
//        title.setText("Редактирование: " + cargoName);

        loadCargoData(cargoName);
    }

    private void clearEditFields() {
        VBox editPanelContent = (VBox) editPanel.getChildren().get(1);
        for (int i = 1; i < editPanel.getChildren().size() - 2; i++) {
            VBox fieldBox = (VBox) editPanel.getChildren().get(i);
            TextField field = (TextField) fieldBox.getChildren().get(1);
            field.setText("");
        }
    }

    private void loadCargoData(String cargoName) {
        Cargo loadCargo = new Cargo();

        for(Cargo cargo : cargos) {
            if (cargo.getName().equals(cargoName)) {
                loadCargo = cargo;
            }
        }

        VBox editPanelContent = (VBox) editPanel.getChildren().get(1);

        VBox nameBox = (VBox) editPanel.getChildren().get(1);
        TextField nameField = (TextField) nameBox.getChildren().get(1);
        nameField.setText(cargoName);

//        for (int i = 2; i < editPanel.getChildren().size() - 1; i++) {
//            VBox fieldBox = (VBox) editPanel.getChildren().get(i);
//            TextField field = (TextField) fieldBox.getChildren().get(1);
//            field.setText("Значение для " + cargoName);
//        }
        VBox nameBox1 = (VBox) editPanel.getChildren().get(2);
        TextField nameField1 = (TextField) nameBox1.getChildren().get(1);
        nameField1.setText(String.valueOf(loadCargo.getSpeedOnConnector()));

        VBox nameBox2 = (VBox) editPanel.getChildren().get(3);
        TextField nameField2 = (TextField) nameBox2.getChildren().get(1);
        nameField2.setText(String.valueOf(loadCargo.getColor()));

        VBox nameBox3 = (VBox) editPanel.getChildren().get(4);
        TextField nameField3 = (TextField) nameBox3.getChildren().get(1);
        nameField3.setText(loadCargo.getImgPath());
    }

    private void saveCargo(String cargoName, String speed, String color, String imgPath) {
        for(Cargo cargo : cargos) {
            if (cargo.getName().equals(cargoName)) {
                return;
            }
        }
        try {
            Cargo saveCargo = new Cargo();
            saveCargo.setId(++cargoIdCounter);
            saveCargo.setName(cargoName);
            saveCargo.setSpeedOnConnector(Double.parseDouble(speed));
            saveCargo.setColor(Color.valueOf(color));
            saveCargo.setImgPath(imgPath);
            cargos.add(saveCargo);
            System.out.println("Сохранение данных груза...");
        }
        catch (Exception e) {
            System.out.println("пупупупу");
        }
    }
}
