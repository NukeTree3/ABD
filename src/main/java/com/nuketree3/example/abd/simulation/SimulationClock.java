package com.nuketree3.example.abd.simulation;

import lombok.Data;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Phaser;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

@Data
public class SimulationClock {
    private volatile long currentTick = 0;
    private volatile boolean paused = false;
    private volatile double speedMultiplier = 1.0;
    private final long baseTickIntervalMs = 100;
    private final Phaser tickPhaser;
    private final ReentrantLock pauseLock = new ReentrantLock();
    private final Condition resumeCondition = pauseLock.newCondition();
    private final Set<Thread> registeredThreads = ConcurrentHashMap.newKeySet();

    public SimulationClock() {
        this.tickPhaser = new Phaser(1); // Главный поток управления
    }

    public void registerThread() {
        pauseLock.lock();
        try {
            if (registeredThreads.add(Thread.currentThread())) {
                tickPhaser.register();
            }
        } finally {
            pauseLock.unlock();
        }
    }

    public void unregisterThread() {
        pauseLock.lock();
        try {
            if (registeredThreads.remove(Thread.currentThread())) {
                tickPhaser.arriveAndDeregister();
            }
        } finally {
            pauseLock.unlock();
        }
    }

    public void awaitNextTick() throws InterruptedException {
        System.out.println("1");
        // Сначала регистрируем поток, если еще не зарегистрирован
        registerThread();

        pauseLock.lock();
        try {
            while (paused) {
                resumeCondition.await();
            }
        } finally {
            pauseLock.unlock();
        }

        System.out.println("2");
        // Главный поток управляет тактом
        System.out.println(Thread.currentThread().equals(getMainThread()));
        if (Thread.currentThread().equals(getMainThread())) {
            // Ждем, пока все рабочие потоки не будут готовы
            tickPhaser.arriveAndAwaitAdvance();
            System.out.println("3.5");
            currentTick++;

            System.out.println("3");
            // Задержка для контроля скорости
            try {
                Thread.sleep(getAdjustedTickInterval());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else {
            // Рабочие потоки просто ждут следующего такта
            tickPhaser.arriveAndAwaitAdvance();
        }
    }

    public void startSimulation() {
        setPaused(false);
        // Главный поток начинает такт
        new Thread(this::runMainTickLoop).start();
    }

    private void runMainTickLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                awaitNextTick();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private Thread getMainThread() {
        // Возвращает главный поток управления (можно хранить ссылку)
        return Thread.currentThread(); // Упрощенная версия
    }

    public void setPaused(boolean paused) {
        pauseLock.lock();
        try {
            this.paused = paused;
            if (!paused) {
                resumeCondition.signalAll();
            }
        } finally {
            pauseLock.unlock();
        }
    }

    public void setSpeedMultiplier(double multiplier) {
        this.speedMultiplier = Math.max(0.1, Math.min(10.0, multiplier));
    }

    public long getAdjustedTickInterval() {
        return (long) (baseTickIntervalMs / speedMultiplier);
    }

    public void shutdown() {
        // Корректное завершение всех потоков
        setPaused(false);
        registeredThreads.forEach(Thread::interrupt);
        tickPhaser.forceTermination();
    }
}