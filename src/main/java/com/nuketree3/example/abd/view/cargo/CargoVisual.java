package com.nuketree3.example.abd.view.cargo;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import javafx.geometry.Point2D;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import lombok.Data;

@Data
public class CargoVisual {
    private Cargo cargo;
    private Circle circle;
    private Point2D selfPosition;
    private Point2D startPosition;
    private Point2D endPosition;
    private boolean isVisible;

    public CargoVisual(Cargo cargo) {
        this.cargo = cargo;
        circle = createCircle(null);
        isVisible = false;
    }

    public CargoVisual(Cargo cargo, String imgPath) {
        this.cargo = cargo;
        circle = createCircle(imgPath);
        isVisible = false;
    }

    private Circle createCircle(String imgPath) {
        Circle circle = new Circle(8);
        if(imgPath != null) {
            Image img = new Image(imgPath);
//            circle.setFill(img);
        }
        else{
            circle.setFill(Color.SILVER);
        }
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(1);

        // Добавляем подсказку
        Tooltip tooltip = new Tooltip(cargo.getName() + " (ID: " + cargo.getId() + ")");
        Tooltip.install(circle, tooltip);

        return circle;
    }

    public void updatePosition() {
        if (isVisible) {
//            circle.setCenterX(position.getX());
//            circle.setCenterY(position.getY());
            circle.setCenterX(startPosition.getX() + (endPosition.getX() - startPosition.getX()) * cargo.getPositionOnConnector());
            circle.setCenterY(startPosition.getY() + (endPosition.getY() - startPosition.getY()) * cargo.getPositionOnConnector());
        }
    }

    public void setVisible(boolean visible) {
        this.isVisible = visible;
        circle.setVisible(visible);
    }

    //    public void updatePosition() {
//        selfPosition = new Point2D.Double(
//                positionStart.getX() + (positionEnd.getX() - positionStart.getX()) * positionOnConnector,
//                positionStart.getY() + (positionEnd.getY() - positionStart.getY()) * positionOnConnector);
//    }
}
