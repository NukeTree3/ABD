package com.nuketree3.example.abd.view.producer;

import com.nuketree3.example.abd.ConnectorException;
import com.nuketree3.example.abd.domain.ModeChanger;
import com.nuketree3.example.abd.domain.MutableBoolean;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.enums.Mode;
import com.nuketree3.example.abd.ui.ProducerSettingWindow;
import com.nuketree3.example.abd.view.connector.ConnectorVisual;
import com.nuketree3.example.abd.view.connector.ConnectorVisualManager;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Cursor;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Data
public class ProducerVisualManager {
    private int id;
    private ConnectorVisualManager connectorVisualManager;
    private final List<ProducerVisual> producerVisuals;
    private ModeChanger mode;
    private Pane canvas;
    private ProducerVisual selectedProducer;
    @Setter
    private ProducerSettingWindow producerSettingWindow;
    @Setter
    private BooleanProperty isInfoVisible;

    public ProducerVisualManager(ModeChanger mode, ConnectorVisualManager connectorVisualManager, Pane canvas, BooleanProperty isInfoVisible) {
        this.producerVisuals = new ArrayList<>();
        this.connectorVisualManager = connectorVisualManager;
        this.mode = mode;
        this.canvas = canvas;
        this.isInfoVisible = isInfoVisible;
    }


    public ProducerVisual createProducerVisual(double x, double y) {
        ProducerVisual visual = new ProducerVisual(mode, x, y, id, isInfoVisible);
        id++;
        setupDragHandlers(visual.getBox());
        addSetupForSelected(visual);
        producerVisuals.add(visual);
        return visual;
    }

    private void addSetupForSelected(ProducerVisual visual) {
        visual.getBox().setOnMouseClicked(mouseEvent -> {
            if (mouseEvent.getButton() == MouseButton.PRIMARY) {
                System.out.println("()()()()()()()()()");
                System.out.println(mode.toString());
                if (mouseEvent.getClickCount() == 2) {
                    setFirstChoseForConnecting(visual);
                } else if (mouseEvent.getClickCount() == 1 && mode.getMode().equals(Mode.Connecting)) {
                    setSecondChoseForConnecting(visual);
                }else{
                    mode.setMode(Mode.Moving);
                }
            }else if(mouseEvent.getButton() == MouseButton.SECONDARY){
                producerSettingWindow.addContent(visual.getProducer());
                producerSettingWindow.showAt(mouseEvent.getScreenX(), mouseEvent.getScreenY());
            }
        });

    }

    public void deleteProducerVisual(Producer visual) {
        for(ProducerVisual producerVisual : producerVisuals){
            if(producerVisual.getProducer().equals(visual)){
                producerVisuals.remove(producerVisual);
                connectorVisualManager.deleteConnectorWithThisProducer(visual);
                canvas.getChildren().remove(producerVisual.getBox());
                break;
            }
        }
    }

    private ProducerVisual findProducerByVBox(VBox vbox) {
        for (ProducerVisual producer : producerVisuals) {
            if (producer.getBox().equals(vbox)) {
                return producer;
            }
        }
        return null;
    }

    private void setFirstChoseForConnecting(ProducerVisual visual) {
        System.out.println("первый готов");
        mode.setMode(Mode.Connecting);
        selectedProducer = visual;
    }

    private void setSecondChoseForConnecting(ProducerVisual visual) {
        if (!visual.equals(selectedProducer) && mode.getMode().equals(Mode.Connecting) && selectedProducer != null) {
            System.out.println("второй готов");
            addConnector(selectedProducer, visual);
            selectedProducer = null;
        }
    }



/*
    private void createConnectorBetweenTwoProducer(Pane canvas, VBox vboxStart) {
        canvas.setOnMouseClicked(event -> {
            System.out.println("____________________________________");
            System.out.println(event.getButton() == MouseButton.PRIMARY);
            System.out.println(event.getTarget().getClass().getName());
            System.out.println(event.getTarget() instanceof VBox);
            System.out.println(mode.equals(Mode.Connecting));
            System.out.println("____________________________________");
            if (event.getButton() == MouseButton.PRIMARY && event.getTarget() instanceof VBox && mode.equals(Mode.Connecting)) {
                VBox vbox = (VBox) event.getTarget();
                try {
                    connectorVisualManager.addConnector(findProducerByVBox(vboxStart), findProducerByVBox(vbox));
                    event.consume();
                }
                catch (ConnectorException e) {
                    mode = Mode.Moving;
                }
            }
        });
    }
*/
    public void addConnector(ProducerVisual producerVisualStart, ProducerVisual producerVisualEnd) {
//        if(producerVisualStart != null && producerVisualEnd != null && !producerVisualStart.equals(producerVisualEnd)) {
//            Connector connector = new Connector();
//            connector.setStart(producerVisualStart.getProducer());
//            connector.setEnd(producerVisualEnd.getProducer());
//            ConnectorVisual connectorVisual = new ConnectorVisual(connector, canvas);
//            connectorVisual.setIsInfoVisible(isInfoVisible);
//            connectorVisual.setStart(producerVisualStart);
//            connectorVisual.setEnd(producerVisualEnd);
//            connectorVisualManager.addConnection(connectorVisual);
//            mode = Mode.Moving;
//        }else {
//            throw new ConnectorException("Error adding connector between producer and connector");
//        }
        connectorVisualManager.createConnectorVisual(producerVisualStart, producerVisualEnd);
    }

    public void setupDragHandlers(Pane node) {
        System.out.println(node.getLayoutX() + "," + node.getLayoutY());
        final double[] dragDelta = new double[2];
        final boolean[] isDragging = {false};

        node.setOnMousePressed(event -> {
            System.out.println("+++++++++++++++++");
            System.out.println(mode.toString());
            System.out.println(mode.getMode().equals(connectorVisualManager.getMode()));
            if (event.getButton() == MouseButton.PRIMARY &&mode.getMode().equals(Mode.Moving)) {
                dragDelta[0] = event.getX();
                dragDelta[1] = event.getY();
                node.setCursor(Cursor.CLOSED_HAND);
                isDragging[0] = true;

                node.toFront();
                node.setStyle(node.getStyle() +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 10, 0, 0, 3);");

                event.consume();
            }
        });

        node.setOnMouseDragged(event -> {
            if (isDragging[0] && event.getButton() == MouseButton.PRIMARY && mode.getMode().equals(Mode.Moving)) {

                Pane canvas = (Pane) node.getParent();
                double scaleX = canvas.getScaleX();
                double scaleY = canvas.getScaleY();

                double newX = node.getLayoutX() + (event.getX() - dragDelta[0]) / scaleX;
                double newY = node.getLayoutY() + (event.getY() - dragDelta[1]) / scaleY;

                newX = Math.max(0, Math.min(newX, canvas.getWidth() - node.getWidth()));
                newY = Math.max(0, Math.min(newY, canvas.getHeight() - node.getHeight()));

                node.setLayoutX(newX);
                node.setLayoutY(newY);

                connectorVisualManager.updateConnectionsForNode((VBox) node);

                event.consume();
            }
        });

        node.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY && isDragging[0] && mode.getMode().equals(Mode.Moving)) {
                node.setCursor(Cursor.DEFAULT);
                isDragging[0] = false;

                String currentStyle = node.getStyle();
                node.setStyle(currentStyle.replace(
                        "dropshadow(three-pass-box, rgba(0,0,0,0.5), 10, 0, 0, 3)",
                        "dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2)"
                ));
                System.out.println("Блок перемещен в: " + node.getLayoutX() + ", " + node.getLayoutY());

                event.consume();
            }
        });

        node.setOnMouseEntered(event -> {
            if (!isDragging[0]) {
                node.setCursor(Cursor.OPEN_HAND);
                String currentStyle = node.getStyle();
                if (!currentStyle.contains("dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 0, 2)")) {
                    node.setStyle(currentStyle.replace(
                            "dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2)",
                            "dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 0, 2)"
                    ));
                }
            }
        });

        node.setOnMouseExited(event -> {
            if (!isDragging[0]) {
                node.setCursor(Cursor.DEFAULT);
                String currentStyle = node.getStyle();
                if (currentStyle.contains("dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 0, 2)")) {
                    node.setStyle(currentStyle.replace(
                            "dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 0, 2)",
                            "dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2)"
                    ));
                }
            }
        });
    }

    public List<Producer> getProducers() {
        return producerVisuals.stream()
                .map(ProducerVisual::getProducer)
                .collect(Collectors.toList());
    }

    public ObservableList<Producer> getObservableProducers() {
        ObservableList<Producer> list = FXCollections.observableArrayList();
        list.addAll(getProducers());
        return list;
    }
}
