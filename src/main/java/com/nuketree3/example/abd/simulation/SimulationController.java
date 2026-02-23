package com.nuketree3.example.abd.simulation;

import com.nuketree3.example.abd.add.news.ThreadPoolManager;
import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.connector.ConnectorThreadGet;
import com.nuketree3.example.abd.domain.connector.ConnectorThreadMove;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.domain.producer.ProducerThread;
import com.nuketree3.example.abd.view.cargo.CargoVisualManager;
import com.nuketree3.example.abd.view.connector.ConnectorVisualManager;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SimulationController {
//    @Getter
//    private final SimulationClock clock;
//    private ConnectorVisualManager visualManager;
//    private final List<ConnectorThreadMove> moveThreads = new ArrayList<>();
//    private final List<ProducerThread> producerThreads = new ArrayList<>();
//    private final List<ConnectorThreadGet> getThreads = new ArrayList<>();
//
//    public SimulationController(ConnectorVisualManager visualManager) {
//        this.visualManager = visualManager;
//        this.clock = new SimulationClock(); // ожидаем ~10 потоков
//    }
//
//
//
//    public void initializeSimulation(List<Producer> producers, List<Connector> connectors, List<Cargo> cargos) {
//        // Создаем потоки для производителей
//        for (Producer producer : producers) {
//            ProducerThread thread = new ProducerThread(clock, producer);
//            producerThreads.add(thread);
//        }
//
//        // Создаем потоки для коннекторов
//        for (Connector connector : connectors) {
//            ConnectorThreadMove moveThread = new ConnectorThreadMove(clock, connector);
//            ConnectorThreadGet getThread = new ConnectorThreadGet(clock, connector);
//            moveThreads.add(moveThread);
//            getThreads.add(getThread);
//        }
//    }
//
//    public void startSimulation() {
//
//        clock.setPaused(false);
//        moveThreads.forEach(Thread::start);
//        producerThreads.forEach(Thread::start);
//        getThreads.forEach(Thread::start);
//        visualManager.startAnimation();
//    }
//
//    public void pauseSimulation() {
//        clock.setPaused(true);
//    }
//
//    public void resumeSimulation() {
//        clock.setPaused(false);
//    }
//
//    public void setSimulationSpeed(double multiplier) {
//        clock.setSpeedMultiplier(multiplier);
//    }
//
//    public void stopSimulation() {
//        // Останавливаем все потоки
//        moveThreads.forEach(ConnectorThreadMove::stopThread);
//        producerThreads.forEach(ProducerThread::stopThread);
//        getThreads.forEach(ConnectorThreadGet::stopThread);
//
//        // Ждем завершения
//        try {
//            for (Thread thread : moveThreads) {
//                thread.join(1000);
//            }
//            for (Thread thread : producerThreads) {
//                thread.join(1000);
//            }
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//    }
    @Getter
    private final ThreadPoolManager threadPoolManager;
    private final ConnectorVisualManager visualManager;
    @Getter
    private final SimulationClock clock;
    private List<Producer> producers;
    private List<Connector> connectors;

    public SimulationController(ConnectorVisualManager visualManager) {
        this.visualManager = visualManager;
        this.clock = new SimulationClock();
        this.threadPoolManager = new ThreadPoolManager(clock);
    }

    public void initializeSimulation(List<Producer> producers, List<Connector> connectors) {
        validateConnections(producers, connectors);
        this.producers = producers;
        this.connectors = connectors;

        initializeTestResources(producers);
    }

    private void validateConnections(List<Producer> producers, List<Connector> connectors) {
        System.out.println("=== ПРОВЕРКА СВЯЗЕЙ ===");

        for (Connector connector : connectors) {
            Producer start = connector.getStart();
            Producer end = connector.getEnd();

            if (start == null || end == null) {
                System.err.println("ОШИБКА: Connector " + connector.hashCode() +
                        " имеет неверные связи (start=" + start + ", end=" + end + ")");
            } else {
                System.out.println("Connector " + connector.hashCode() +
                        ": " + start.getId() + " -> " + end.getId());
            }
        }
    }

    private void initializeTestResources(List<Producer> producers) {
        for (Producer producer : producers) {
            if (producer.getCargoStorageInput().isEmpty() && producer.getRecipes() != null) {
                Recipe recipe = producer.getRecipes();

                for (Map.Entry<Cargo, Integer> entry : recipe.getInput().entrySet()) {
                    Cargo cargo = entry.getKey();
                    int amount = entry.getValue() * 10;
                    producer.getCargoStorageInput().put(cargo, amount);

                    System.out.println("Добавлено " + amount + " единиц " +
                            cargo.getName() + " в Producer " + producer.getId());
                }
            }
        }
    }

    public void startSimulation() {
        System.out.println("=== ЗАПУСК СИМУЛЯЦИИ ===");

        for (Producer producer : producers) {
            System.out.println("Producer " + producer.getId() +
                    " имеет рецепт: " + (producer.getRecipes() != null ? producer.getRecipes().getName() : "нет") +
                    ", входных ресурсов: " + producer.getCargoStorageInput().size() +
                    ", выходных ресурсов: " + producer.getCargoStorageOutput().size());
        }

        threadPoolManager.startSimulation(producers, connectors);

        if (visualManager != null) {
            visualManager.startAnimation();
        }
    }

    public void pauseSimulation() {
        threadPoolManager.pauseSimulation();
    }

    public void resumeSimulation() {
        threadPoolManager.resumeSimulation();
    }

    public void stopSimulation() {
        threadPoolManager.stopSimulation();
    }

    public void setSimulationSpeed(double multiplier) {
        threadPoolManager.setSimulationSpeed(multiplier);
    }

    public void printSimulationStatus() {
        List<Producer> producers = threadPoolManager.getProducers();
        List<Connector> connectors = threadPoolManager.getConnectors();

        System.out.println("\n=== ТЕКУЩИЙ СТАТУС ===");

        for (Producer producer : producers) {
            int totalInput = producer.getCargoStorageInput().values()
                    .stream().mapToInt(Integer::intValue).sum();
            int totalOutput = producer.getCargoStorageOutput().values()
                    .stream().mapToInt(Integer::intValue).sum();

            System.out.println(String.format(
                    "Producer %s: входные=%d, выходные=%d, статус=%s",
                    producer.getId(), totalInput, totalOutput, producer.getStatus()
            ));
        }

        for (Connector connector : connectors) {
            System.out.println(String.format(
                    "Connector %d: грузов в пути=%d/%d",
                    connector.hashCode(),
                    connector.getCargosPositions().size(),
                    connector.getConcurrentCapacity()
            ));
        }
    }
}