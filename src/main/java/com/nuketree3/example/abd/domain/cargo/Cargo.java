package com.nuketree3.example.abd.domain.cargo;

import com.nuketree3.example.abd.enums.CargoStatus;
import javafx.scene.paint.Color;
import lombok.Data;

import java.awt.geom.Point2D;
import java.time.Instant;
import java.time.LocalDateTime;

@Data
public class Cargo {
    private int id;
    private String name;
    private CargoStatus status;
    private double positionOnConnector;
    private double speedOnConnector;
    private String imgPath;
    private Color color;

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        return result;
    }
}
