package com.nuketree3.example.abd.domain.producer;


import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.enums.ProducerStatus;
import com.nuketree3.example.abd.producerinterfaces.ProductionRole;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import lombok.Data;

import java.awt.geom.Point2D;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class Producer extends ObjectNode {
//    private String id;
//    private String name;
    private Recipe recipes;
    //private Color color;
//    private VBox vbox;
//    private Point2D location;
    private ProducerStatus status;
    private List<ProductionRole> roles;
    private ConcurrentHashMap<Cargo, Integer> cargoStorageInput;
    private ConcurrentHashMap<Cargo, Integer> cargoStorageOutput;

    public Producer(){
        cargoStorageInput = new ConcurrentHashMap<>();
        cargoStorageOutput = new ConcurrentHashMap<>();
        status = ProducerStatus.Waiting;
    }

}
