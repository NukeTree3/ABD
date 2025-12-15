package com.nuketree3.example.abd.ui;

import com.nuketree3.example.abd.domain.ModeChanger;
import com.nuketree3.example.abd.enums.Mode;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.Getter;
import lombok.Setter;

import java.util.function.Consumer;

public class DraggableWindow extends VBox {
    private double xOffset = 0;
    private double yOffset = 0;
    @Getter
    private ModeChanger mode;


    public DraggableWindow(double width, double height, ModeChanger mode) {
        setupDraggable();
        setupStyle(width, height);
//        setupContent();
        this.mode = mode;
    }

    private void setupStyle(double width, double height) {
        this.setStyle("-fx-background-color: white; -fx-border-color: #BDC3C7; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");
        this.setPrefSize(width, height);
        this.setMinSize(width, height);
        this.setMaxSize(width, height);
        this.setVisible(false);
    }

    private void setupDraggable() {
        HBox titleBar = new HBox();
        titleBar.setStyle("-fx-background-color: #2C3E50; -fx-padding: 5;");
        titleBar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Окно настроек");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        Button closeButton = new Button("×");
        closeButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");
        closeButton.setOnAction(e -> {
            this.setVisible(false);
            System.out.println("DFJKPLSJOHIBGFCDCFGHJBKNLMJHYGTFD");
            mode.setMode(Mode.Moving);
        });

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

    public void addContent(Pane content) {
        this.getChildren().add(content);
    }

//    private void setupContent() {
//        this.getChildren().add(mainContent);
//    }


    public void showAt(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
        this.setVisible(true);
        this.toFront();
    }
}