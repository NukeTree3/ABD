package com.nuketree3.example.abd.ui;

import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.view.connector.ConnectorVisual;
import com.nuketree3.example.abd.view.producer.ProducerVisual;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class Loader implements Serializable {
    private List<Cargo> cargos;
    private List<Recipe> recipes;
    private List<ProducerVisual> producers;
    private List<ConnectorVisual> connectors;

    public void loadInCanvas(Pane canvas) {
        canvas.getChildren().addAll(producers.stream().map(ProducerVisual::getBox).toList());
        canvas.getChildren().addAll(connectors.stream().map(ConnectorVisual::getLine).toList());
        canvas.getChildren().addAll(connectors.stream().map(ConnectorVisual::getText).toList());
    }
}
