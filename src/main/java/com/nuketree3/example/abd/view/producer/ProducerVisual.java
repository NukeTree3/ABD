package com.nuketree3.example.abd.view.producer;

import com.nuketree3.example.abd.ConnectorException;
import com.nuketree3.example.abd.domain.ModeChanger;
import com.nuketree3.example.abd.domain.MutableBoolean;
import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.enums.Mode;
import com.nuketree3.example.abd.producerinterfaces.ProductionRole;
import com.nuketree3.example.abd.view.connector.ConnectorVisual;
import javafx.beans.property.BooleanProperty;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import lombok.Data;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

@Data
public class ProducerVisual {
    private BooleanProperty isInfoVisible;
    private Producer producer;
    private VBox box;
    private ModeChanger mode;

    public ProducerVisual(ModeChanger mode, double x, double y, int id, BooleanProperty isInfoVisible) {
        this.producer = new Producer();
        this.isInfoVisible = isInfoVisible;
        this.producer.setId(id+"");
        this.producer.setName("Producer" + id);

        this.mode = mode;
        box = new VBox();
        box.setStyle(
                "-fx-background-color: #4CAF50; " +
                        "-fx-border-color: #2E7D32; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );
        box.setPrefSize(120, 80);

        box.getChildren().add(getTextInfo());

        setPosition(x,y);
    }

    public ProducerVisual(String id, String name, Recipe recipe, List<ProductionRole> productionRoles, ConcurrentHashMap<Cargo, Integer> cargoStorageInput, ConcurrentHashMap<Cargo, Integer> cargoStorageOutput) {
        this.producer = new Producer();
        producer.setId(id);
        producer.setName(name);
        producer.setRecipes(recipe);
        producer.setRoles(productionRoles);
        producer.setCargoStorageInput(cargoStorageInput);
        producer.setCargoStorageOutput(cargoStorageOutput);
        box = new VBox();
        box.setPrefSize(120, 80);
    }

    public ProducerVisual(Producer producer) {
        this.producer = producer;
        box = new VBox();
        box.setPrefSize(120, 80);
    }

    public void setPosition(double x, double y) {
//        box.setTranslateX(x);
//        box.setTranslateY(y);
        box.setLayoutX(x);
        box.setLayoutY(y);
    }

    public Point2D getPosition() {
        return new Point2D(box.getLayoutX(), box.getLayoutY());
    }

    public void setId(int id) {
        this.producer.setId(id+"");
    }

    public Text getTextInfo(){
        Text text = new Text();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(producer.getName());
        stringBuilder.append("\n");
        if(producer.getRecipes() != null) {
            stringBuilder.append(producer.getRecipes().getName());
            stringBuilder.append("\n");
        }
        stringBuilder.append(producer.getStatus().toString());
        text.setText(stringBuilder.toString());
        text.setTranslateY(75);
        text.visibleProperty().bind(isInfoVisible);
        //text.setVisible(isInfoVisible.getValue());
        return text;
    }

    public void notVisible() {
        isInfoVisible.set(false);
        box.setVisible(false);
    }
}