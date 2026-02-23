package com.nuketree3.example.abd.domain.connector;


import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.producer.Producer;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

@Data
public class Connector {
    private Producer start;
    private Producer end;
    private int concurrentCapacity;
    private List<Cargo> cargosPositions;
    private double movementSpeed;

    private final Object lock = new Object();

    public Connector() {
        cargosPositions = new ArrayList<>();
        concurrentCapacity = 1;
        movementSpeed = 0.5;
    }

    public boolean addCargo(Cargo cargo) {
        synchronized (lock) {
            if (cargosPositions.size() < concurrentCapacity) {
                return cargosPositions.add(cargo);
            }
            return false;
        }
    }

    public boolean removeCargo(Cargo cargo) {
        synchronized (lock) {
            return cargosPositions.remove(cargo);
        }
    }

    public List<Cargo> getCargosPositionsSnapshot() {
        synchronized (lock) {
            return new ArrayList<>(cargosPositions);
        }
    }

    public int getCargoCount() {
        synchronized (lock) {
            return cargosPositions.size();
        }
    }

    public boolean isEmpty() {
        synchronized (lock) {
            return cargosPositions.isEmpty();
        }
    }

    public boolean isFull() {
        synchronized (lock) {
            return cargosPositions.size() >= concurrentCapacity;
        }
    }
}