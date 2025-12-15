package com.nuketree3.example.abd.view.cargo;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class CargoVisualManager {
    private final Pane canvas;
    private List<CargoVisual> cargoVisuals;
    private AnimationTimer animationTimer;

    public CargoVisualManager(Pane canvas) {
        cargoVisuals = new ArrayList<>();
        this.canvas = canvas;
        //setupAnimationTimer();
    }

    private void setupAnimationTimer() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateAllCargoVisuals();
            }
        };
    }

    public void registerCargo(Cargo cargo) {
        CargoVisual visual = new CargoVisual(cargo);
        cargoVisuals.add(visual);
        canvas.getChildren().add(visual.getCircle());
    }
//
//    public void unregisterCargo(Cargo cargo) {
//        CargoVisual visual = cargoVisuals.remove(cargo);
//        if (visual != null) {
//            canvas.getChildren().remove(visual.getCircle());
//        }
//    }

    public void updateAllCargoVisuals() {
        for (CargoVisual visual : cargoVisuals) {
            Cargo cargo = visual.getCargo();

            // Показываем/скрываем визуал в зависимости от статуса
            switch (cargo.getStatus()) {
                case IN_WAY:
                    visual.setVisible(true);
                    visual.updatePosition();
                    break;
                case WAITING:
                case FINISHED:
                default:
                    visual.setVisible(false);
            }
        }
    }

    public void startRendering() {
        animationTimer.start();
    }

    public void stopRendering() {
        animationTimer.stop();
    }
}