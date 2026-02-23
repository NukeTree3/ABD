package com.nuketree3.example.abd.view;

import com.nuketree3.example.abd.add.TMOTab;
import com.nuketree3.example.abd.add.network.NetworkAnalysisTab;
import com.nuketree3.example.abd.add.news.ThreadPoolManager;
import com.nuketree3.example.abd.domain.ModeChanger;
import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.Stopwatch;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.enums.Mode;
import com.nuketree3.example.abd.simulation.SimulationClock;
import com.nuketree3.example.abd.simulation.SimulationController;
import com.nuketree3.example.abd.ui.*;
import com.nuketree3.example.abd.view.cargo.CargoVisual;
import com.nuketree3.example.abd.view.cargo.CargoVisualManager;
import com.nuketree3.example.abd.view.connector.ConnectorVisual;
import com.nuketree3.example.abd.view.connector.ConnectorVisualManager;
import com.nuketree3.example.abd.view.producer.ProducerVisual;
import com.nuketree3.example.abd.view.producer.ProducerVisualManager;
import javafx.application.Application;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


public class ABDApplication extends Application {

    private ProducerVisualManager producerVisualManager;
    private ConnectorVisualManager connectorVisualManager;
    private CargoVisualManager cargoVisualManager;

    private SimulationController simulationController;
    private ThreadPoolManager threadPoolManager;
    private List<Producer> producers;
    private List<Connector> connectors;
    private List<Cargo> cargos;
    private List<Recipe> recipes;
    private ModeChanger mode;

    private DraggableWindow draggableWindow;
    private RecipeSettingWindow recipeSettingWindow;
    private CargoSettingWindow cargoSettingWindow;
    private ProducerSettingWindow producerSettingWindow;
    private ConnectorSettingWindow connectorSettingWindow;

    private BooleanProperty isInfoVisible;
    private Stopwatch time;
    private StringProperty info;
    //private CargoVisualManager cargoVisualManager;
    private Pane canvas;
    private TMOTab tmoTab;
    private TabPane tabPane;

    @Override
    public void start(Stage primaryStage) {
        mode = new ModeChanger(Mode.Moving);
        isInfoVisible = new SimpleBooleanProperty(true);
        producers = new ArrayList<>();
        connectors = new ArrayList<>();
        cargos = new ArrayList<>();
        recipes = new ArrayList<>();

        time = new Stopwatch();
        info = new SimpleStringProperty();
        info.set("⚙");

        canvas = new Pane();
        canvas.setPrefSize(2000, 2000);
        canvas.setStyle("-fx-background-color: white;");

        cargoSettingWindow = new CargoSettingWindow(cargos);
        recipeSettingWindow = new RecipeSettingWindow(cargos, recipes);
        producerSettingWindow = new ProducerSettingWindow(500, 800, mode, canvas);
        connectorSettingWindow = new ConnectorSettingWindow(400, 400, mode, canvas);
        producerSettingWindow.setRecipes(recipes);
        producerSettingWindow.setCargos(cargos);

        cargoVisualManager = new CargoVisualManager(canvas);
        connectorVisualManager = new ConnectorVisualManager(canvas, isInfoVisible, mode);

        simulationController = new SimulationController(connectorVisualManager);
        //SimulationClock simulationClock = new SimulationClock();
        //threadPoolManager = new ThreadPoolManager(simulationClock);


        producerVisualManager = new ProducerVisualManager(mode, connectorVisualManager, canvas, isInfoVisible);
        producerVisualManager.setProducerSettingWindow(producerSettingWindow);
        producerSettingWindow.setProducerVisualManager(producerVisualManager);

        connectorSettingWindow.setConnectorVisualManager(connectorVisualManager);
        connectorVisualManager.setConnectorSettingWindow(connectorSettingWindow);

        setupTabs();

        BorderPane root = new BorderPane();
        root.setTop(createTopMenu(canvas));
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Складская логистика - Симулятор с ТМО-анализом");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

//    public void setCargo(Cargo cargo) {
//
//        cargoVisualManager.registerCargo(cargo);
//    }


    private void setupTabs() {
        tabPane = new TabPane();

        Tab mainTab = new Tab("Рабочее пространство");
        mainTab.setClosable(false);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        scrollPane.setContent(canvas);

        StackPane workspaceContainer = new StackPane();
        workspaceContainer.getChildren().add(scrollPane);

        createMouseSetup(scrollPane, canvas);

        mainTab.setContent(workspaceContainer);

        tmoTab = new TMOTab(
                connectorVisualManager,
                producerVisualManager);
        tmoTab.setClosable(false);

        NetworkAnalysisTab networkTab = new NetworkAnalysisTab(
                producerVisualManager,
                connectorVisualManager,
                time
        );
        networkTab.setClosable(false);
        tabPane.getTabs().addAll(mainTab, tmoTab, networkTab);

        tabPane.getSelectionModel().select(0);
    }

    private Button createButton() {
        Button button = new Button("start");

        final boolean[] flag = {true};
        button.setOnAction(event -> {

            System.out.println(isInfoVisible.equals(producerVisualManager.getIsInfoVisible()));
            System.out.println(isInfoVisible.getValue() && producerVisualManager.getIsInfoVisible().getValue());
            if (flag[0]) {
                flag[0] = false;
                isInfoVisible.setValue(false);
                System.out.println("start");
                info.set("\uD83D\uDFE5");

                button.setText("Start");
                time.start();

                simulationController.initializeSimulation(
                        producerVisualManager.getProducerVisuals().stream().map(ProducerVisual::getProducer).toList(),
                        connectorVisualManager.getConnectorVisuals().stream().map(ConnectorVisual::getConnector).toList()
                );

//                threadPoolManager.startSimulation(producerVisualManager.getProducerVisuals().stream().map(ProducerVisual::getProducer).toList(),
//                        connectorVisualManager.getConnectorVisuals().stream().map(ConnectorVisual::getConnector).toList());
                simulationController.startSimulation();
            } else {
                if (!simulationController.getClock().isPaused()) {
                    System.out.println("pause");
                    button.setText("Pause");
                    info.set("⚙");
                    time.pause();
//                    cargoVisualManager.stopRendering();
                    //threadPoolManager.pauseSimulation();
                    simulationController.pauseSimulation();
                    isInfoVisible.setValue(true);
                } else {
                    System.out.println("resume");
                    button.setText("Start");
                    info.set("\uD83D\uDFE5");
                    time.start();
//                    cargoVisualManager.startRendering();
                    //threadPoolManager.resumeSimulation();
                    simulationController.resumeSimulation();
                    isInfoVisible.setValue(false);
                }
            }
        });
        return button;
    }

    private HBox createTopMenu(Pane canvas) {
        MenuBar menuBar = new MenuBar();

        Menu menu1 = new Menu("Файл");
        MenuItem item1_1 = new MenuItem("Новый проект");
        MenuItem item1_2 = new MenuItem("Открыть");
        MenuItem item1_3 = new MenuItem("Сохранить");
        menu1.getItems().addAll(item1_1, item1_2, item1_3);

        Menu menu = new Menu("Редактирование");
        MenuItem item_1 = new MenuItem("Рецепты");
        MenuItem item_2 = new MenuItem("Предметы");
        menu.getItems().addAll(item_1, item_2);

        Menu menu2 = new Menu("Правка");
        MenuItem item2_1 = new MenuItem("Отменить");
        MenuItem item2_2 = new MenuItem("Повторить");
        menu2.getItems().addAll(item2_1, item2_2);

        Menu menu3 = new Menu("Настройки");
        MenuItem item3_1 = new MenuItem("Настройки симуляции");
        MenuItem item3_2 = new MenuItem("Внешний вид");
        menu3.getItems().addAll(item3_1, item3_2);

        menuBar.getMenus().addAll(menu1, menu, menu2, menu3);

        item1_1.setOnAction(e -> System.out.println("Новый проект"));
        item1_2.setOnAction(e -> System.out.println("Открыть"));
        item_1.setOnAction(e -> {
            draggableWindow = createSettingsWindow(canvas, 600, 400);
            draggableWindow.addContent(recipeSettingWindow.setupContent());
            draggableWindow.showAt(200, 200);
            mode.setMode(Mode.SettingWindow);
        });
        item_2.setOnAction(e -> {
            draggableWindow = createSettingsWindow(canvas, 600, 450);
            draggableWindow.addContent(cargoSettingWindow.setupContent());
            draggableWindow.showAt(200, 200);
            mode.setMode(Mode.SettingWindow);
        });

        Text text = new Text();
        text.textProperty().bind(time.displayTimeProperty());
        Button button = createButton();

        Button buttonForTimeChange = createButtonForTimeChange();

        HBox topContainer = new HBox();
        topContainer.setStyle("-fx-background-color: #f0f0f0; -fx-alignment: center-left;");

        topContainer.getChildren().addAll(menuBar, text,  button,  buttonForTimeChange);

        HBox.setHgrow(menuBar, Priority.ALWAYS);

        return topContainer;
    }

    private Button createButtonForTimeChange() {
        Button button = new Button();
        button.textProperty().bind(info);
        button.setOnAction(e -> {
            if(time.isRunning()){
                time.reset();
            }else {

            }
        });
        return button;
    }


    private DraggableWindow createSettingsWindow(Pane canvas, int width, int height) {
        DraggableWindow window = new DraggableWindow(width, height, mode);
        canvas.getChildren().add(window);
        return window;
    }

    private void applySettings(double speed, double scale) {
        System.out.println("Применены настройки: скорость=" + speed + ", масштаб=" + scale);
    }


    private Pane createWorkspace(Pane canvas) {
        StackPane workspaceContainer = new StackPane();

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);


        canvas.setPrefSize(2000, 2000);
        canvas.setStyle("-fx-background-color: white;");

        scrollPane.setContent(canvas);
        workspaceContainer.getChildren().add(scrollPane);

        createMouseSetup(scrollPane, canvas);


        return workspaceContainer;
    }

//    private double lastMouseX;
//    private double lastMouseY;

    private void createMouseSetup(ScrollPane scrollPane, Pane canvas) {
        final double SCALE_DELTA = 1.05;
        final double MIN_SCALE = 0.1;
        final double MAX_SCALE = 5.0;

        canvas.setScaleX(1.0);
        canvas.setScaleY(1.0);
        canvas.setTranslateX(0.0);
        canvas.setTranslateY(0.0);

        scrollPane.setOnScroll(event -> {

            event.consume();
//            if(draggableWindow != null) {
//                System.out.println(mode);
//                System.out.println(draggableWindow.getMode());
//                System.out.println(mode.equals(draggableWindow.getMode()));
//            }
            if(!mode.getMode().equals(Mode.SettingWindow)) {
                double oldScale = canvas.getScaleX();
                double scaleFactor = (event.getDeltaY() > 0) ? SCALE_DELTA : 1 / SCALE_DELTA;
                double newScale = oldScale * scaleFactor;

                newScale = Math.max(MIN_SCALE, Math.min(newScale, MAX_SCALE));

                if (newScale == oldScale) {
                    return;
                }

                Point2D mousePointInCanvas = canvas.sceneToLocal(event.getSceneX(), event.getSceneY());

                double smoothFactor = 1.0 / (1.0 + Math.abs(newScale - 1.0) * 0.3);

                double deltaX = mousePointInCanvas.getX() * (newScale - oldScale) * smoothFactor;
                double deltaY = mousePointInCanvas.getY() * (newScale - oldScale) * smoothFactor;

                double newTranslateX = canvas.getTranslateX() - deltaX;
                double newTranslateY = canvas.getTranslateY() - deltaY;

                canvas.setScaleX(newScale);
                canvas.setScaleY(newScale);
                canvas.setTranslateX(newTranslateX);
                canvas.setTranslateY(newTranslateY);
            }
        });

        //makeDraggable(canvas);


        ContextMenu contextMenu = createContextMenu(canvas);

        scrollPane.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.SECONDARY && !(event.getTarget() instanceof VBox) && !(event.getTarget() instanceof Line)) {
                lastClickX = event.getX();
                lastClickY = event.getY();

                contextMenu.show(scrollPane, event.getScreenX(), event.getScreenY());
                event.consume();
            } else {
                contextMenu.hide();
            }
        });

        scrollPane.setOnMousePressed(event -> {
            if (event.getButton() != MouseButton.SECONDARY) {
                contextMenu.hide();
            }
        });
    }

    private double lastClickX;
    private double lastClickY;

    private ContextMenu createContextMenu(Pane canvas) {
        ContextMenu contextMenu = new ContextMenu();

        Menu createMenu = new Menu("Создать");

        Menu blocksMenu = new Menu("Блоки");
        MenuItem producerBlock = new MenuItem("Producer");
        MenuItem storageBlock = new MenuItem("Storage");
        MenuItem processorBlock = new MenuItem("Processor");
        MenuItem receiverBlock = new MenuItem("Receiver");
        blocksMenu.getItems().addAll(producerBlock, storageBlock, processorBlock, receiverBlock);

        MenuItem createConnector = new MenuItem("Текстовое описание");


        createMenu.getItems().addAll(blocksMenu, createConnector);

        MenuItem editItem = new MenuItem("Редактировать");
        MenuItem deleteItem = new MenuItem("Удалить");

        contextMenu.getItems().addAll(createMenu, editItem, deleteItem);

        producerBlock.setOnAction(e -> handleCreateProducer(canvas));
        storageBlock.setOnAction(e -> System.out.println("storage"));
        processorBlock.setOnAction(e -> System.out.println("processor"));
        receiverBlock.setOnAction(e -> System.out.println("receiver"));

        //createConnector.setOnAction(e -> createConnectorBetweenTwoProducer(canvas));

        editItem.setOnAction(e -> {
            //producerSettingWindow.showAt(200,200);
        });
        deleteItem.setOnAction(e -> handleDelete());

        return contextMenu;
    }

//    private Producer findProducerByVBox(VBox vbox) {
//        return producers.stream()
//                .filter(p -> p.getVbox() == vbox)
//                .findFirst()
//                .orElse(null);
//    }

//    private void createConnectorBetweenTwoProducer(Pane canvas) {
//        final int[] click = {0};
//        Producer[] producersCon = {null, null};
//        canvas.setOnMouseClicked(event -> {
//            if (event.getButton() == MouseButton.PRIMARY && event.getTarget() instanceof VBox){
//                VBox vbox = (VBox) event.getTarget();
//                Producer producer = findProducerByVBox(vbox);
//
//                if (producer != null) {
//                    if(click[0] == 0) {
//                        producersCon[0] = producer;
//                        click[0] = 1;
//                    }
//                    if(click[0] == 1) {
//                        if(producer != producersCon[0]) {
//                            producersCon[1] = producer;
//                            click[0] = 2;
//                            Connector connector = new Connector();
//                            connector.setStart(producersCon[0]);
//                            connector.setEnd(producersCon[1]);
//                            connectors.add(connector);
//                            System.out.println("Готово");
//                        }
//
//                    }
//                    event.consume();
//                }
//            }
//        });
//    }


//    private void
//    \(Pane canvas, VBox vboxStart) {
//        canvas.setOnMouseClicked(event -> {
//            System.out.println("____________________________________");
//            System.out.println(event.getButton() == MouseButton.PRIMARY);
//            System.out.println(event.getTarget().getClass().getName());
//            System.out.println(event.getTarget() instanceof VBox);
//            System.out.println(mode.equals(Mode.Connecting));
//            System.out.println("____________________________________");
//            if (event.getButton() == MouseButton.PRIMARY && event.getTarget() instanceof VBox && mode.equals(Mode.Connecting)) {
//                VBox vbox = (VBox) event.getTarget();
//                Producer producer = findProducerByVBox(vbox);
//
//                if (producer != null) {
//                        if (vbox != vboxStart) {
//                            Connector connector = new Connector();
//                            connector.setStart(findProducerByVBox(vboxStart));
//                            connector.setEnd(producer);
//                            connectors.add(connector);
//                            System.out.println("Готово");
//                            System.out.println("change to " + mode);
//                            mode = Mode.Moving;
//                        }
//
//                    event.consume();
//                }
//
//            }else {
//                System.out.println("3change to " + mode);
//                mode = Mode.Moving;
//            }
//        });
//
//    }

    private void handleCreateProducer(Pane canvas) {
        System.out.println("Создание Producer в позиции: " + lastClickX + ", " + lastClickY);

//        VBox producerBox = createProducerBox(canvas, lastClickX, lastClickY);
//
//        producerBox.setLayoutX(lastClickX - producerBox.getPrefWidth() / 2);
//        producerBox.setLayoutY(lastClickY - producerBox.getPrefHeight() / 2);

        ProducerVisual producerVisual = producerVisualManager.createProducerVisual(lastClickX, lastClickY);
        Cargo cargo = new Cargo();
        cargo.setId(1);
        cargo.setName("Cargo");
        cargo.setSpeedOnConnector(0.02);

        Cargo cargo1 = new Cargo();
        cargo1.setId(2);
        cargo1.setName("Cargo2");
        cargo1.setSpeedOnConnector(2);

        Cargo cargo2 = new Cargo();
        cargo2.setId(3);
        cargo2.setName("Cargo3");
        cargo2.setSpeedOnConnector(2);

        ConcurrentHashMap<Cargo, Integer> cargoStorageOutput = new ConcurrentHashMap<>();
        cargoStorageOutput.put(cargo, 10);
        cargoStorageOutput.put(cargo1, 20);
        cargoStorageOutput.put(cargo2, 3);

        producerVisual.getProducer().setCargoStorageOutput(cargoStorageOutput);

//        setCargo(cargo);

        canvas.getChildren().add(producerVisual.getBox());

    }

//    private VBox createProducerBox(Pane canvas, double x, double y) {
//        VBox box = new VBox();
//        box.setPrefSize(120, 80);
    /// /        box.setStyle(
    /// /                "-fx-background-color: #4CAF50; " +
    /// /                        "-fx-border-color: #2E7D32; " +
    /// /                        "-fx-border-width: 2; " +
    /// /                        "-fx-border-radius: 5; " +
    /// /                        "-fx-background-radius: 5; " +
    /// /                        "-fx-padding: 10; " +
    /// /                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2);"
    /// /        );
    /// /
    /// /        Label title = new Label("Producer");
    /// /        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");
    /// /
    /// /        String id = generateProducerId();
    /// /        Label idLabel = new Label("ID: " + id);
    /// /        idLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10;");
    /// /
    /// /        Label statusLabel = new Label("Status: Active");
    /// /        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10;");
    /// /
    /// /        box.getChildren().addAll(title, idLabel, statusLabel);
    /// /        box.setSpacing(5);
    /// /        box.setAlignment(Pos.CENTER);
//
//
//        box.setOnMouseClicked(event -> {
//            if (event.getClickCount() == 2) {
//                System.out.println("gfbhdsnjpfgnbjrfkdmlfgrkbhj rtfpobth j");
//                System.out.println("1change to " + mode);
//                mode = Mode.Connecting;
//                System.out.println("2change to " + mode);
//                createConnectorBetweenTwoProducer(canvas, box);
//            }
//        });
//        Producer producer = new Producer();
//        producer.setVbox(box);
//        producer.setId(id);
//        producer.setLocation(new Point((int) x, (int) y));
//
//        Cargo cargo = new Cargo();
//        cargo.setId(1);
//        cargo.setName("Wood");
//        cargo.setSpeedOnConnector(0.01);
//        cargo.setStatus(CargoStatus.WAITING);
//
//        for (int i = 0; i < 10; i++) {
//            cargoVisualManager.registerCargo(cargo);
//            cargos.add(cargo);
//        }
//
//
//
//        ConcurrentHashMap<Cargo, Integer> hm = new ConcurrentHashMap<>();
//        hm.put(cargo, 10);
//
//        producer.setCargoStorageOutput(hm);
//
//        producers.add(producer);
//        return box;
//    }

    private void handleCreateStorage(Pane canvas) {
        System.out.println("Создание Storage в позиции: " + lastClickX + ", " + lastClickY);

        VBox storageBox = createStorageBox();
        storageBox.setLayoutX(lastClickX - storageBox.getPrefWidth() / 2);
        storageBox.setLayoutY(lastClickY - storageBox.getPrefHeight() / 2);

        canvas.getChildren().add(storageBox);
        makeDraggable(storageBox);
    }

    private VBox createStorageBox() {
        VBox box = new VBox();
        box.setPrefSize(120, 80);
        box.setStyle(
                "-fx-background-color: #2196F3; " +
                        "-fx-border-color: #0D47A1; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );

        Label title = new Label("Storage");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");

        Label idLabel = new Label("ID: " + generateStorageId());
        idLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10;");

        box.getChildren().addAll(title, idLabel);
        box.setAlignment(Pos.CENTER);

        return box;
    }

    private void handleCreateProcessor(Pane canvas) {
        System.out.println("Создание Processor в позиции: " + lastClickX + ", " + lastClickY);

        VBox processorBox = createProcessorBox();
        processorBox.setLayoutX(lastClickX - processorBox.getPrefWidth() / 2);
        processorBox.setLayoutY(lastClickY - processorBox.getPrefHeight() / 2);

        canvas.getChildren().add(processorBox);
        makeDraggable(processorBox);
    }

    private VBox createProcessorBox() {
        VBox box = new VBox();
        box.setPrefSize(120, 80);
        box.setStyle(
                "-fx-background-color: #FF9800; " +
                        "-fx-border-color: #E65100; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );

        Label title = new Label("Processor");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");

        box.getChildren().add(title);
        box.setAlignment(Pos.CENTER);

        return box;
    }

    private void handleCreateReceiver(Pane canvas) {
        System.out.println("Создание Receiver в позиции: " + lastClickX + ", " + lastClickY);

        VBox receiverBox = createReceiverBox();
        receiverBox.setLayoutX(lastClickX - receiverBox.getPrefWidth() / 2);
        receiverBox.setLayoutY(lastClickY - receiverBox.getPrefHeight() / 2);

        canvas.getChildren().add(receiverBox);
        makeDraggable(receiverBox);
    }

    private VBox createReceiverBox() {
        VBox box = new VBox();
        box.setPrefSize(120, 80);
        box.setStyle(
                "-fx-background-color: #9C27B0; " +
                        "-fx-border-color: #4A148C; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );

        Label title = new Label("Receiver");
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");

        box.getChildren().add(title);
        box.setAlignment(Pos.CENTER);

        return box;
    }

    private int storageCounter = 0;

    private String generateStorageId() {
        return "STOR_" + (++storageCounter);
    }

    private void makeDraggable(Pane node) {
        System.out.println(node.getLayoutX() + "," + node.getLayoutY());
        final double[] dragDelta = new double[2];
        final boolean[] isDragging = {false};

        node.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY && mode.getMode().equals(Mode.Moving)) {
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

    private void handleEditProducer(VBox producerBox) {
        System.out.println("Редактирование Producer: " + producerBox.getId());

        producerBox.setStyle(
                "-fx-background-color: #81C784; " +
                        "-fx-border-color: #2E7D32; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 5; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 8, 0, 0, 3);"
        );
    }

    private void handleEdit() {
        System.out.println("Редактирование...");
    }

    private void handleDelete() {
        System.out.println("Удаление...");
    }

}
