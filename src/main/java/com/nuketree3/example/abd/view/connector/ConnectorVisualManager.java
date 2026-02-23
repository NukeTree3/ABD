package com.nuketree3.example.abd.view.connector;

import com.nuketree3.example.abd.ConnectorException;
import com.nuketree3.example.abd.domain.ModeChanger;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.enums.Mode;
import com.nuketree3.example.abd.ui.ConnectorSettingWindow;
import com.nuketree3.example.abd.view.cargo.CargoVisual;
import com.nuketree3.example.abd.view.cargo.CargoVisualManager;
import com.nuketree3.example.abd.view.producer.ProducerVisual;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Data
public class ConnectorVisualManager {
    private List<ConnectorVisual> connectorVisuals;
    private ModeChanger mode;
    private Pane canvas;
    private CargoVisualManager cargoVisualManager;
    private BooleanProperty isInfoVisible;
    private ConnectorSettingWindow connectorSettingWindow;

    public ConnectorVisualManager(Pane canvas, BooleanProperty isInfoVisible, ModeChanger mode) {
        this.canvas = canvas;
        connectorVisuals = new ArrayList<>();
        this.isInfoVisible = isInfoVisible;
        this.mode = mode;
    }

    public void deleteConnector(Connector connector) {
        for(ConnectorVisual connectorVisual : connectorVisuals) {
            if(connectorVisual.getConnector().equals(connector)) {
                canvas.getChildren().remove(connectorVisual.getLine());
                canvas.getChildren().remove(connectorVisual.getText());
            }
        }
    }

    public void createConnectorVisual(ProducerVisual producerVisualStart, ProducerVisual producerVisualEnd) {
        ConnectorVisual connectorVisual;
        System.out.println(producerVisualStart);
        System.out.println(producerVisualEnd);
        System.out.println(!producerVisualStart.equals(producerVisualEnd));
        System.out.println(mode.toString());
        if(producerVisualStart != null && producerVisualEnd != null && !producerVisualStart.equals(producerVisualEnd)) {
            Connector connector = new Connector();
            connector.setStart(producerVisualStart.getProducer());
            connector.setEnd(producerVisualEnd.getProducer());
            connectorVisual = new ConnectorVisual(connector, canvas);
            connectorVisual.setIsInfoVisible(isInfoVisible);
            connectorVisual.setStart(producerVisualStart);
            connectorVisual.setEnd(producerVisualEnd);
            addConnection(connectorVisual);
            setupConnectorSettingWindow(connectorVisual);
        }else {
            //throw new ConnectorException("Error adding connector between producer and connector");
        }
        mode.setMode(Mode.Moving);
    }

    public void setupConnectorSettingWindow(ConnectorVisual connectorVisual) {
        connectorVisual.getLine().setOnMouseClicked(event -> {
            if(event.getButton() == MouseButton.SECONDARY) {
                connectorSettingWindow.addContent(connectorVisual.getConnector());
                connectorSettingWindow.showAt(event.getX(), event.getY());
            }
        });
    }

    public void drawConnector(ConnectorVisual connectorVisual) {

        Line line = connectorVisual.printLine();
        line.setStroke(Color.BLACK);
        line.setStrokeWidth(2);

        canvas.getChildren().addAll(line, connectorVisual.getPaneText());
        connectorVisual.setLine(line);
    }

    public void addConnection(ConnectorVisual connectorVisual) {
        connectorVisuals.add(connectorVisual);
        drawConnector(connectorVisual);
    }

    public void updateConnectionsForNode(VBox movedBox) {
        for (ConnectorVisual connector : connectorVisuals) {
            if (connector.getStart().getBox().equals(movedBox) ||
                    connector.getEnd().getBox().equals(movedBox)) {

                updateConnectorLine(connector);
            }
        }
    }

    private void updateConnectorLine(ConnectorVisual connector) {
        Line line = connector.getLine();
        VBox startBox = connector.getStart().getBox();
        VBox endBox = connector.getEnd().getBox();

        line.setStartX(startBox.getLayoutX() + startBox.getWidth() / 2);
        line.setStartY(startBox.getLayoutY() + startBox.getHeight() / 2);
        line.setEndX(endBox.getLayoutX() + endBox.getWidth() / 2);
        line.setEndY(endBox.getLayoutY() + endBox.getHeight() / 2);

        Pane text = connector.getText();
        text.setLayoutX((startBox.getLayoutX() + endBox.getLayoutX())/2);
        text.setLayoutY((startBox.getLayoutY() + endBox.getLayoutY())/2);
    }

    public void startAnimation() {
        for (ConnectorVisual connector : connectorVisuals) {
            connector.startRendering();
        }
    }

    public void deleteConnectorWithThisProducer(Producer visual) {
        List<ConnectorVisual> removeVisualConnectorList = new ArrayList<>();
        for (ConnectorVisual connector : connectorVisuals) {
            System.out.println("()__()");
            if(connector.getStart().getProducer().equals(visual) || connector.getEnd().getProducer().equals(visual)) {
                System.out.println("fngkjdnjvnkjdnsfvijc");
                removeVisualConnectorList.add(connector);
                canvas.getChildren().remove(connector.getText());
                canvas.getChildren().remove(connector.getLine());
            }
        }
        connectorVisuals.removeAll(removeVisualConnectorList);
    }

//    private void updateCargoPosition(){
//        cargoVisualManager.updateAllCargoVisuals();
//    }
//    private Point2D setPositionStart(ConnectorVisual connector) {
//        Point2D startPosition = new Point2D(connector.getStart().getBox().getLayoutX(), connector.getStart().getBox().getLayoutY());
//
//    }
//
//    private Point2D setPositionEnd(ConnectorVisual connector) {
//        Point2D endPosition = new Point2D(connector.getEnd().getBox().getLayoutX(), connector.getEnd().getBox().getLayoutY());
//
//    }
//
//    public void updateCargosPosition(){
//        for (CargoVisual cargoVisual : cargoVisualManager.getCargoVisuals()){
//            Cargo cargo = cargoVisual.getCargo();
//
//            // Показываем/скрываем визуал в зависимости от статуса
//            switch (cargo.getStatus()) {
//                case IN_WAY:
//                    cargoVisual.setVisible(true);
//                    cargoVisual.updatePosition();
//                    break;
//                case WAITING:
//                case FINISHED:
//                default:
//                    cargoVisual.setVisible(false);
//            }
//        }
//        for(ConnectorVisual connectorVisual : connectorVisuals){
//            for(Cargo cargo : connectorVisual.getConnector().getCargosPositions()){
//                switch (cargo.getStatus()) {
//                    case IN_WAY:
//                        CargoVisual cargoVisual = new CargoVisual(cargo);
//                        cargoVisual.setVisible(true);
//                        cargoVisual.updatePosition();
//                        break;
//                    case WAITING:
//                    case FINISHED:
//                    default:
//                        cargoVisual.setVisible(false);
//                }
//            }
//        }
//    }

    public List<Connector> getConnectors() {
        return connectorVisuals.stream()
                .map(ConnectorVisual::getConnector)
                .collect(Collectors.toList());
    }

    public ObservableList<Connector> getObservableConnectors() {
        ObservableList<Connector> list = FXCollections.observableArrayList();
        list.addAll(getConnectors());
        return list;
    }
}
