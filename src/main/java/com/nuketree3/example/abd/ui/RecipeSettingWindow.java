package com.nuketree3.example.abd.ui;

import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RecipeSettingWindow {

    private ListView<String> recipeList;
    private List<Cargo> cargos;
    private List<Recipe> recipes;
    private VBox editPanel;
    private Button addButton;

    private TextField nameField;
    private TextField descriptionField;
    private TextField recipeTimeField;
    private VBox inputResourcesContainer;
    private VBox outputResourcesContainer;
    private Label editTitle;

    public RecipeSettingWindow(List<Cargo> cargos, List<Recipe> recipes) {
        this.recipes = recipes;
        this.cargos = cargos;
    }

    public VBox createLeftPanel() {
        VBox leftPanel = new VBox();
        leftPanel.setSpacing(10);
        leftPanel.setPrefWidth(200);
        leftPanel.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-padding: 10;");

        Label listTitle = new Label("Список рецептов");
        listTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        addButton = new Button("+ Добавить рецепт");
        addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14; -fx-pref-width: 150;");
        addButton.setOnAction(e -> showAddRecipePanel());

        recipeList = new ListView<>();
        recipeList.setPrefHeight(300);
        recipeList.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1;");

        updateRecipeList();

        recipeList.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        showEditRecipePanel(newValue);
                    }
                }
        );

        leftPanel.getChildren().addAll(listTitle, addButton, recipeList);
        return leftPanel;
    }

    private void updateRecipeList() {
        ObservableList<String> items = FXCollections.observableArrayList(
                recipes.stream()
                        .map(Recipe::getName)
                        .collect(Collectors.toList())
        );
        recipeList.setItems(items);
    }

    public HBox setupContent() {
        HBox mainContent = new HBox();
        mainContent.setMinWidth(500);
        mainContent.setSpacing(10);
        mainContent.setPadding(new Insets(10));
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        VBox leftPanel = createLeftPanel();

        editPanel = createEditPanel();
        ScrollPane scrollPane = new ScrollPane(editPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(350);

        mainContent.getChildren().addAll(leftPanel, scrollPane);

        editPanel.setVisible(false);
        return mainContent;
    }

    public VBox createEditPanel() {
        VBox editPanel = new VBox();
        editPanel.setSpacing(15);
        editPanel.setPrefWidth(350);
        editPanel.setStyle("-fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-padding: 15; -fx-background-color: #F9F9F9;");
        editPanel.setAlignment(Pos.TOP_LEFT);

        editTitle = new Label("Редактирование рецепта");
        editTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");

        VBox nameBox = new VBox(5);
        Label nameLabel = new Label("Имя рецепта:");
        nameField = new TextField();
        nameField.setPrefWidth(300);
        nameBox.getChildren().addAll(nameLabel, nameField);

        Label description = new Label("Описание:");
        descriptionField = new TextField();
        descriptionField.setPrefWidth(300);
        descriptionField.setPrefHeight(50);
        nameBox.getChildren().addAll(description, descriptionField);

        Label recipeTime = new Label("Время создания:");
        recipeTimeField = new TextField();
        recipeTimeField.setPrefWidth(300);
        nameBox.getChildren().addAll(recipeTime, recipeTimeField);

        VBox inputPanel = createResourcePanel("Входные ресурсы:", true);

        inputResourcesContainer = (VBox) inputPanel.getChildren().get(1);

        VBox outputPanel = createResourcePanel("Выходные ресурсы:", false);

        outputResourcesContainer = (VBox) outputPanel.getChildren().get(1);

        Button saveButton = new Button("Сохранить рецепт");
        saveButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        saveButton.setOnAction(e -> {
            saveRecipe(nameField.getText(), descriptionField.getText(), recipeTimeField.getText(), inputPanel, outputPanel);
            updateRecipeList();
        });

        Button deleteButton = new Button("Удалить рецепт");
        deleteButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150;");
        deleteButton.setOnAction(e -> deleteRecipe());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(saveButton, deleteButton);

        editPanel.getChildren().addAll(editTitle, nameBox, inputPanel, outputPanel, buttonBox);
        editPanel.setVisible(false);

        return editPanel;
    }

    private VBox createResourcePanel(String title, boolean isInput) {
        VBox resourcePanel = new VBox(10);
        resourcePanel.setStyle("-fx-border-color: #ECF0F1; -fx-border-width: 1; -fx-padding: 10; -fx-background-color: white;");

        Label sectionTitle = new Label(title);
        sectionTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        VBox resourcesContainer = new VBox(8);

        Button addResourceButton = new Button("+ Добавить ресурс");
        addResourceButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-size: 12;");
        addResourceButton.setOnAction(e -> {
            addResourceRow(resourcesContainer, isInput, null, null);
        });

        addResourceRow(resourcesContainer, isInput, null, null);

        resourcePanel.getChildren().addAll(sectionTitle, resourcesContainer, addResourceButton);

        return resourcePanel;
    }

    private void addResourceRow(VBox container, boolean isInput, String cargoName, Integer count) {
        HBox resourceRow = new HBox(10);
        resourceRow.setAlignment(Pos.CENTER_LEFT);
        resourceRow.setPadding(new Insets(5, 0, 5, 0));

        ChoiceBox<String> cargoChoice = new ChoiceBox<>(
                FXCollections.observableArrayList(
                        cargos.stream()
                                .map(Cargo::getName)
                                .collect(Collectors.toList())
                )
        );
        cargoChoice.setPrefWidth(180);

        if (cargoName != null) {
            cargoChoice.setValue(cargoName);
        }

        TextField countField = new TextField();
        countField.setPrefWidth(70);
        countField.setPromptText("Кол-во");

        if (count != null) {
            countField.setText(String.valueOf(count));
        }

        Button removeButton = new Button("×");
        removeButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-min-width: 25; -fx-min-height: 25;");
        removeButton.setOnAction(e -> {
            if (container.getChildren().size() > 1) {
                container.getChildren().remove(resourceRow);
            }
        });

        resourceRow.getChildren().addAll(cargoChoice, countField, removeButton);
        container.getChildren().add(resourceRow);
    }

    private void saveRecipe(String name, String description, String time, VBox inputPanel, VBox outputPanel) {
        if (name == null || name.trim().isEmpty()) {
            showAlert("Ошибка", "Введите имя рецепта");
            return;
        }


        if(time == null || time.trim().isEmpty()) {
            showAlert("Ошибка", "Введите время создания");
        }

        HashMap<Cargo, Integer> inputResources = extractResourcesFromPanel(inputPanel);
        HashMap<Cargo, Integer> outputResources = extractResourcesFromPanel(outputPanel);

        if (inputResources.isEmpty() || outputResources.isEmpty()) {
            showAlert("Ошибка", "Заполните входные и выходные ресурсы");
            return;
        }

        String selectedRecipe = recipeList.getSelectionModel().getSelectedItem();

        if (selectedRecipe != null && selectedRecipe.equals(name)) {
            Recipe recipe = recipes.stream()
                    .filter(r -> r.getName().equals(selectedRecipe))
                    .findFirst()
                    .orElse(null);

            if (recipe != null) {
                recipe.setDescription(description);
                recipe.setTimeToCraftInMilSeconds(Integer.parseInt(time));
                recipe.setInput(inputResources);
                recipe.setOutput(outputResources);
                showAlert("Успех", "Рецепт '" + name + "' обновлен");
            }
        } else {
            Recipe recipe = new Recipe();
            recipe.setName(name);
            recipe.setInput(inputResources);
            recipe.setOutput(outputResources);
            recipes.add(recipe);
            showAlert("Успех", "Рецепт '" + name + "' сохранен");
        }

        clearEditFields();
        editPanel.setVisible(false);
    }

    private void deleteRecipe() {
        String selected = recipeList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            recipes.removeIf(r -> r.getName().equals(selected));
            updateRecipeList();
            clearEditFields();
            editPanel.setVisible(false);
            showAlert("Успех", "Рецепт '" + selected + "' удален");
        } else {
            showAlert("Ошибка", "Выберите рецепт для удаления");
        }
    }

    private HashMap<Cargo, Integer> extractResourcesFromPanel(VBox panel) {
        HashMap<Cargo, Integer> resources = new HashMap<>();

        VBox resourcesContainer = (VBox) panel.getChildren().get(1);

        for (Node node : resourcesContainer.getChildren()) {
            if (node instanceof HBox) {
                HBox resourceRow = (HBox) node;

                if (resourceRow.getChildren().size() >= 3) {
                    ChoiceBox<String> cargoChoice = (ChoiceBox<String>) resourceRow.getChildren().get(0);
                    TextField countField = (TextField) resourceRow.getChildren().get(1);

                    String cargoName = cargoChoice.getValue();
                    String countText = countField.getText();

                    if (cargoName != null && !cargoName.isEmpty() &&
                            countText != null && !countText.isEmpty()) {

                        try {
                            int count = Integer.parseInt(countText);
                            if (count > 0) {
                                Cargo cargo = findCargoByName(cargoName);
                                if (cargo != null) {
                                    resources.put(cargo, count);
                                }
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Неверный формат");
                        }
                    }
                }
            }
        }

        return resources;
    }

    private Cargo findCargoByName(String name) {
        return cargos.stream()
                .filter(cargo -> cargo.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    private void showAddRecipePanel() {
        editPanel.setVisible(true);
        recipeList.getSelectionModel().clearSelection();
        editTitle.setText("Добавление нового рецепта");
        clearEditFields();
    }

    private void showEditRecipePanel(String recipeName) {
        editPanel.setVisible(true);
        editTitle.setText("Редактирование рецепта: " + recipeName);
        loadRecipeData(recipeName);
    }

    private void clearEditFields() {
        nameField.clear();

        clearResourceContainer(inputResourcesContainer);
        clearResourceContainer(outputResourcesContainer);

        addResourceRow(inputResourcesContainer, true, null, null);
        addResourceRow(outputResourcesContainer, false, null, null);
    }

    private void clearResourceContainer(VBox container) {
        container.getChildren().clear();
    }

    private void loadRecipeData(String recipeName) {
        Recipe recipe = recipes.stream()
                .filter(r -> r.getName().equals(recipeName))
                .findFirst()
                .orElse(null);

        if (recipe == null) {
            return;
        }

        nameField.setText(recipe.getName());
        descriptionField.setText(recipe.getDescription());
        recipeTimeField.setText(String.valueOf(recipe.getTimeToCraftInMilSeconds()));

        clearResourceContainer(inputResourcesContainer);
        clearResourceContainer(outputResourcesContainer);

        if (recipe.getInput() != null && !recipe.getInput().isEmpty()) {
            for (Map.Entry<Cargo, Integer> entry : recipe.getInput().entrySet()) {
                addResourceRow(inputResourcesContainer, true, entry.getKey().getName(), entry.getValue());
            }
        } else {
            addResourceRow(inputResourcesContainer, true, null, null);
        }

        if (recipe.getOutput() != null && !recipe.getOutput().isEmpty()) {
            for (Map.Entry<Cargo, Integer> entry : recipe.getOutput().entrySet()) {
                addResourceRow(outputResourcesContainer, false, entry.getKey().getName(), entry.getValue());
            }
        } else {
            addResourceRow(outputResourcesContainer, false, null, null);
        }
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}