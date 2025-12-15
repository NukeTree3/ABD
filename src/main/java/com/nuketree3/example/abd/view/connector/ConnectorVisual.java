package com.nuketree3.example.abd.view.connector;

import com.nuketree3.example.abd.domain.MutableBoolean;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.view.cargo.CargoVisual;
import com.nuketree3.example.abd.view.producer.ProducerVisual;
import javafx.animation.AnimationTimer;
import javafx.beans.property.BooleanProperty;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Data
public class ConnectorVisual {
    private Pane canvas;
    private Connector connector;
    private ProducerVisual start;
    private ProducerVisual end;
    private Line line;
    private Pane text;
    private List<CargoVisual> cargoVisuals;
    private BooleanProperty isInfoVisible;

    public ConnectorVisual(Connector connector, Pane canvas) {
        this.connector = connector;
        this.canvas = canvas;
        cargoVisuals = new ArrayList<>();
        setupAnimationTimer(canvas);
    }

    public Line printLine() {
        line = new Line();
        line.setStartX(start.getBox().getLayoutX() + start.getBox().getWidth() / 2);
        line.setStartY(start.getBox().getLayoutY() + start.getBox().getHeight() / 2);
        line.setEndX(end.getBox().getLayoutX() + end.getBox().getWidth() / 2);
        line.setEndY(end.getBox().getLayoutY() + end.getBox().getHeight() / 2);
        return line;
    }

    public Pane getPaneText(){
        this.text = new Pane();
        Text textc = new Text();
        String stringBuilder = connector.getCargosPositions().size() +
                "\n";
        textc.setText(stringBuilder);

        text.getChildren().add(textc);

        text.setLayoutX((start.getBox().getLayoutX() + end.getBox().getLayoutX())/2);
        text.setLayoutY((start.getBox().getLayoutY() + end.getBox().getLayoutY())/2);

        text.setTranslateY(30);
        text.visibleProperty().bind(isInfoVisible);
        //text.setVisible(isInfoVisible.getValue());
        return text;
    }


    public void updateCargoPosition(Pane canvas) {
        System.out.println("()()()()()()()()()()()()()()()()()()()()()()()()" + connector.getCargosPositions().size());
        for (Cargo cargo : connector.getCargosPositions()) {
            CargoVisual cargoVisual = new CargoVisual(cargo);
            cargoVisual.setStartPosition(start.getPosition());
            cargoVisual.setEndPosition(end.getPosition());
            cargoVisual.setVisible(true);
            cargoVisual.updatePosition();
            cargoVisuals.add(cargoVisual);
            canvas.getChildren().add(cargoVisual.getCircle());
        }
    }

    public void removeCargoVisual(Pane canvas) {
        for (CargoVisual cargoVisual : cargoVisuals) {
            canvas.getChildren().remove(cargoVisual.getCircle());
        }
    }

    private AnimationTimer animationTimer;


    private void setupAnimationTimer(Pane canvas) {
        animationTimer = new AnimationTimer() {
            boolean flag = true;
            @Override
            public void handle(long now) {
                if (flag) {
                    setAnotherVisual(10.0, 5.0);
                }else {
                    setAnotherVisual(20.0, 5.0);
                }
                try {
                    TimeUnit.MILLISECONDS.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                flag = !flag;
            }
        };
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

    public void setAnotherVisual(double a, double b) {
        line.getStrokeDashArray().addAll(a, b);
    }

}
