package com.nuketree3.example.abd.simulation;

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

public class SimulationController {
    @Getter
    private final SimulationClock clock;
    private ConnectorVisualManager visualManager;
    private final List<ConnectorThreadMove> moveThreads = new ArrayList<>();
    private final List<ProducerThread> producerThreads = new ArrayList<>();
    private final List<ConnectorThreadGet> getThreads = new ArrayList<>();

    public SimulationController(ConnectorVisualManager visualManager) {
        this.visualManager = visualManager;
        this.clock = new SimulationClock(); // ожидаем ~10 потоков
    }



    public void initializeSimulation(List<Producer> producers, List<Connector> connectors, List<Cargo> cargos) {
        // Создаем потоки для производителей
        for (Producer producer : producers) {
            ProducerThread thread = new ProducerThread(clock, producer);
            producerThreads.add(thread);
        }

        // Создаем потоки для коннекторов
        for (Connector connector : connectors) {
            ConnectorThreadMove moveThread = new ConnectorThreadMove(clock, connector);
            ConnectorThreadGet getThread = new ConnectorThreadGet(clock, connector);
            moveThreads.add(moveThread);
            getThreads.add(getThread);
        }
    }

    public void startSimulation() {

        clock.setPaused(false);
        moveThreads.forEach(Thread::start);
        producerThreads.forEach(Thread::start);
        getThreads.forEach(Thread::start);
        visualManager.startAnimation();
    }

    public void pauseSimulation() {
        clock.setPaused(true);
    }

    public void resumeSimulation() {
        clock.setPaused(false);
    }

    public void setSimulationSpeed(double multiplier) {
        clock.setSpeedMultiplier(multiplier);
    }

    public void stopSimulation() {
        // Останавливаем все потоки
        moveThreads.forEach(ConnectorThreadMove::stopThread);
        producerThreads.forEach(ProducerThread::stopThread);
        getThreads.forEach(ConnectorThreadGet::stopThread);

        // Ждем завершения
        try {
            for (Thread thread : moveThreads) {
                thread.join(1000);
            }
            for (Thread thread : producerThreads) {
                thread.join(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}