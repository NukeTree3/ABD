package com.nuketree3.example.abd.add.news;
import com.nuketree3.example.abd.domain.Recipe;
import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;
import com.nuketree3.example.abd.enums.CargoStatus;
import com.nuketree3.example.abd.enums.ProducerStatus;
import com.nuketree3.example.abd.simulation.SimulationClock;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;


public class ThreadPoolManager {
    @Getter
    private final SimulationClock simulationClock;

    private final ExecutorService executor;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private final AtomicBoolean isPaused = new AtomicBoolean(false);

    private final List<Producer> producers = new CopyOnWriteArrayList<>();
    private final List<Connector> connectors = new CopyOnWriteArrayList<>();

    private final AtomicLong simulationTime = new AtomicLong(0);

    public ThreadPoolManager(SimulationClock clock) {
        this.simulationClock = clock;

        int availableProcessors = Runtime.getRuntime().availableProcessors();
        int threadCount = Math.max(8, availableProcessors * 2);

        executor = Executors.newFixedThreadPool(threadCount, r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            return t;
        });
    }

    public ThreadPoolManager(SimulationClock simulationClock, ExecutorService executor) {
        this.simulationClock = simulationClock;
        this.executor = executor;
    }


    public void startSimulation(List<Producer> producers, List<Connector> connectors) {
        if (isRunning.compareAndSet(false, true)) {
            System.out.println("=== ЗАПУСК СИМУЛЯЦИИ ===");
            System.out.println("Продюсеров: " + producers.size());
            System.out.println("Коннекторов: " + connectors.size());

            this.producers.clear();
            this.producers.addAll(producers);
            this.connectors.clear();
            this.connectors.addAll(connectors);

            isPaused.set(false);
            simulationTime.set(0);

            executor.submit(this::simulationMainLoop);

            System.out.println("Симуляция запущена!");
        }
    }

    private void simulationMainLoop() {
        long lastUpdateTime = System.currentTimeMillis();
        long tickCount = 0;

        while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
            try {
                long currentTime = System.currentTimeMillis();
                long elapsed = currentTime - lastUpdateTime;

                if (!isPaused.get() && elapsed >= simulationClock.getAdjustedTickInterval()) {
                    tickCount++;
                    simulationTime.incrementAndGet();
                    lastUpdateTime = currentTime;

                    processAllProducers();
                    processAllConnectors();

                    if (tickCount % 100 == 0) {
                        logSimulationState(tickCount);
                    }
                }

                Thread.sleep(1);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Ошибка в главном цикле симуляции: " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("Главный цикл симуляции остановлен");
    }


    private void processAllProducers() {
        for (Producer producer : producers) {
            try {
                processProducer(producer);
            } catch (Exception e) {
                System.err.println("Ошибка обработки продюсера " + producer.getId() + ": " + e.getMessage());
            }
        }
    }

    private void processProducer(Producer producer) {
        if (canCraft(producer)) {
            craft(producer);
            producer.setStatus(ProducerStatus.Crafting);
        } else {
            producer.setStatus(ProducerStatus.Waiting);
        }
    }

    private boolean canCraft(Producer producer) {
        Recipe recipe = producer.getRecipes();
        if (recipe == null || recipe.getInput() == null) {
            return false;
        }

        for (Map.Entry<Cargo, Integer> entry : recipe.getInput().entrySet()) {
            Cargo requiredCargo = entry.getKey();
            int requiredAmount = entry.getValue();

            Integer availableAmount = producer.getCargoStorageInput().get(requiredCargo);
            if (availableAmount == null || availableAmount < requiredAmount) {
                return false;
            }
        }

        return true;
    }

    private void craft(Producer producer) {
        Recipe recipe = producer.getRecipes();
        if (recipe == null) return;

        System.out.println("Producer " + producer.getId() + " начинает крафт рецепта: " + recipe.getName());

        for (Map.Entry<Cargo, Integer> entry : recipe.getInput().entrySet()) {
            Cargo inputCargo = entry.getKey();
            int amountToRemove = entry.getValue();

            for (Cargo storedCargo : producer.getCargoStorageInput().keySet()) {
                if (storedCargo.equals(inputCargo)) {
                    int currentAmount = producer.getCargoStorageInput().get(storedCargo);
                    int newAmount = currentAmount - amountToRemove;

                    if (newAmount <= 0) {
                        producer.getCargoStorageInput().remove(storedCargo);
                    } else {
                        producer.getCargoStorageInput().put(storedCargo, newAmount);
                    }
                    break;
                }
            }
        }

        for (Map.Entry<Cargo, Integer> entry : recipe.getOutput().entrySet()) {
            Cargo outputCargo = entry.getKey();
            int amountToAdd = entry.getValue();

            Cargo newCargo = cloneCargo(outputCargo);
            newCargo.setStatus(CargoStatus.WAITING);

            producer.getCargoStorageOutput().merge(newCargo, amountToAdd, Integer::sum);

            System.out.println("Producer " + producer.getId() + " создал " + amountToAdd +
                    " единиц груза " + newCargo.getName());
        }

        try {
            Thread.sleep(recipe.getTimeToCraftInMilSeconds());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processAllConnectors() {
        for (Connector connector : connectors) {
            try {
                getCargosFromProducer(connector);
            } catch (Exception e) {
                System.err.println("Ошибка получения грузов из коннектора: " + e.getMessage());
            }
        }

        for (Connector connector : connectors) {
            try {
                moveCargosOnConnector(connector);
            } catch (Exception e) {
                System.err.println("Ошибка перемещения грузов в коннекторе: " + e.getMessage());
            }
        }
    }

    private void getCargosFromProducer(Connector connector) {
        Producer producer = connector.getStart();
        if (producer == null) return;

        synchronized (producer.getCargoStorageOutput()) {
            if (producer.getCargoStorageOutput().isEmpty()) {
                return;
            }

            synchronized (connector.getCargosPositions()) {
                int availableSpace = connector.getConcurrentCapacity() -
                        connector.getCargosPositions().size();

                if (availableSpace <= 0) {
                    return;
                }

                Iterator<Map.Entry<Cargo, Integer>> iterator =
                        producer.getCargoStorageOutput().entrySet().iterator();

                while (iterator.hasNext() && availableSpace > 0) {
                    Map.Entry<Cargo, Integer> entry = iterator.next();
                    Cargo cargo = entry.getKey();
                    int availableAmount = entry.getValue();

                    int toTake = Math.min(availableAmount, availableSpace);

                    for (int i = 0; i < toTake; i++) {
                        Cargo movingCargo = cloneCargo(cargo);
                        movingCargo.setStatus(CargoStatus.IN_WAY);
                        movingCargo.setPositionOnConnector(0.0);
                        connector.getCargosPositions().add(movingCargo);

                        System.out.println("Груз " + movingCargo.getName() +
                                " отправлен с Producer " + producer.getId() +
                                " на Connector " + connector.hashCode());
                    }

                    if (availableAmount == toTake) {
                        iterator.remove();
                    } else {
                        entry.setValue(availableAmount - toTake);
                    }

                    availableSpace -= toTake;
                }
            }
        }
    }

    private void moveCargosOnConnector(Connector connector) {
        synchronized (connector.getCargosPositions()) {
            Iterator<Cargo> iterator = connector.getCargosPositions().iterator();
            List<Cargo> arrivedCargos = new ArrayList<>();

            while (iterator.hasNext()) {
                Cargo cargo = iterator.next();

                double newPosition;
                if(cargo.getSpeedOnConnector() < connector.getMovementSpeed()) {
                    newPosition = cargo.getPositionOnConnector() +
                            (cargo.getSpeedOnConnector() * 0.01);
                    cargo.setPositionOnConnector(newPosition);
                }else {
                    newPosition = cargo.getPositionOnConnector() +
                            (connector.getMovementSpeed() * 0.01);
                    cargo.setPositionOnConnector(newPosition);
                }

                if (newPosition >= 1.0) {
                    arrivedCargos.add(cargo);
                    iterator.remove();
                }
            }

            if (!arrivedCargos.isEmpty()) {
                Producer destination = connector.getEnd();
                if (destination != null) {
                    synchronized (destination.getCargoStorageInput()) {
                        for (Cargo cargo : arrivedCargos) {
                            cargo.setStatus(CargoStatus.FINISHED);

                            boolean found = false;
                            for (Cargo storedCargo : destination.getCargoStorageInput().keySet()) {
                                if (storedCargo.equals(cargo)) {
                                    int current = destination.getCargoStorageInput().get(storedCargo);
                                    destination.getCargoStorageInput().put(storedCargo, current + 1);
                                    found = true;
                                    break;
                                }
                            }

                            if (!found) {
                                destination.getCargoStorageInput().put(cargo, 1);
                            }

                            System.out.println("Груз " + cargo.getName() +
                                    " доставлен в Producer " + destination.getId());
                        }
                    }
                }
            }
        }
    }

    private Cargo cloneCargo(Cargo original) {
        Cargo clone = new Cargo();
        clone.setId(original.getId());
        clone.setName(original.getName());
        clone.setSpeedOnConnector(original.getSpeedOnConnector());
        clone.setColor(original.getColor());
        clone.setImgPath(original.getImgPath());
        return clone;
    }

    private void logSimulationState(long tickCount) {
        System.out.println("\n=== СТАТУС СИМУЛЯЦИИ (тик " + tickCount + ") ===");

        int totalInputCargos = 0;
        int totalOutputCargos = 0;
        int totalMovingCargos = 0;

        for (Producer producer : producers) {
            totalInputCargos += producer.getCargoStorageInput().values()
                    .stream().mapToInt(Integer::intValue).sum();
            totalOutputCargos += producer.getCargoStorageOutput().values()
                    .stream().mapToInt(Integer::intValue).sum();

            System.out.println(String.format(
                    "Producer %s: вход=%d, выход=%d, статус=%s, рецепт=%s",
                    producer.getId(),
                    totalInputCargos,
                    totalOutputCargos,
                    producer.getStatus(),
                    producer.getRecipes() != null ? producer.getRecipes().getName() : "нет"
            ));
        }

        for (Connector connector : connectors) {
            totalMovingCargos += connector.getCargosPositions().size();
            System.out.println(String.format(
                    "Connector %d: грузов=%d, емкость=%d, от=%s, до=%s",
                    connector.hashCode(),
                    connector.getCargosPositions().size(),
                    connector.getConcurrentCapacity(),
                    connector.getStart() != null ? connector.getStart().getId() : "null",
                    connector.getEnd() != null ? connector.getEnd().getId() : "null"
            ));
        }

        System.out.println("ИТОГО: входные=" + totalInputCargos +
                ", выходные=" + totalOutputCargos +
                ", в пути=" + totalMovingCargos);
        System.out.println("============================\n");
    }

    public void pauseSimulation() {
        isPaused.set(true);
        simulationClock.setPaused(true);
        System.out.println("Симуляция приостановлена");
    }

    public void resumeSimulation() {
        isPaused.set(false);
        simulationClock.setPaused(false);
        System.out.println("Симуляция возобновлена");
    }

    public void stopSimulation() {
        if (isRunning.compareAndSet(true, false)) {
            System.out.println("Остановка симуляции...");

            executor.shutdownNow();
            try {
                if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }

            System.out.println("Симуляция остановлена");
        }
    }

    public void setSimulationSpeed(double multiplier) {
        simulationClock.setSpeedMultiplier(multiplier);
        System.out.println("Скорость симуляции установлена: " + multiplier + "x");
    }

    public List<Producer> getProducers() {
        return new ArrayList<>(producers);
    }

    public List<Connector> getConnectors() {
        return new ArrayList<>(connectors);
    }
}