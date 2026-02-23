package com.nuketree3.example.abd.domain.connector;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.enums.CargoStatus;
import com.nuketree3.example.abd.simulation.SimulationClock;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class ConnectorThreadGet extends Thread {
//    private volatile boolean running = true;
    private final SimulationClock clock;
    private final Connector connector;

    public ConnectorThreadGet(SimulationClock clock, Connector connector) {
        this.clock = clock;
        this.connector = connector;
    }

    public void run() {
        System.out.println("ConnectorThreadGet started");
        while (!clock.isPaused() && !Thread.currentThread().isInterrupted()) {
            //System.out.println("ConnectorThreadGet running");
//            try{
//                System.out.println("try");
//                clock.awaitNextTick();
//                System.out.println("clock awake");

            if(!connector.getStart().getCargoStorageOutput().isEmpty()) {
                get();
            }
            else{
                if (connector.getCargosPositions().isEmpty()){
                    try {
                        sleep(5000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    System.out.println("ConnectorThreadGet stopped");
                    clock.setPaused(true);
                }
            }

//            }
//            catch (InterruptedException e) {
//                System.out.println("ex");
//                Thread.currentThread().interrupt();
//                break;
//            }
        }
    }


//    private void get(){
//        for(Cargo cargo : connector.getStart().getCargoStorageOutput().keySet()){
//            System.out.println("getting");
//            for (int i = 0; i < connector.getStart().getCargoStorageOutput().get(cargo); i++) {
////                ConcurrentMap<Cargo, Double> hashMap = new ConcurrentHashMap<>();
//                cargo.setStatus(CargoStatus.IN_WAY);
////                hashMap.put(cargo, 0.0);
//                cargo.setPositionOnConnector(0.0);
//                connector.getCargosPositions().add(cargo);
//            }
////            cargo.setPositionStart(connector.getStart().getLocation());
////            cargo.setPositionEnd(connector.getEnd().getLocation());
//            if(connector.getStart().getCargoStorageOutput().get(cargo) > 1){
//                connector.getStart().getCargoStorageOutput().put(cargo, connector.getStart().getCargoStorageOutput().get(cargo) - 1);
//            }else {
//                connector.getStart().getCargoStorageOutput().remove(cargo);
//            }
//        }
//        try {
//            Thread.sleep(16); // ~60 FPS
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//    }

private void get(){
    for(Cargo cargo : connector.getStart().getCargoStorageOutput().keySet()){
        System.out.println("getting");
        for (int i = 0; i < connector.getStart().getCargoStorageOutput().get(cargo); i++) {

            if (connector.getCargosPositions().size() >= connector.getConcurrentCapacity()) {
                break;
            }

            cargo.setStatus(CargoStatus.IN_WAY);
            cargo.setPositionOnConnector(0.0);
            connector.getCargosPositions().add(cargo);
        }

        if(connector.getStart().getCargoStorageOutput().get(cargo) > 1){
            connector.getStart().getCargoStorageOutput().put(cargo,
                    connector.getStart().getCargoStorageOutput().get(cargo) - 1);
        }else {
            connector.getStart().getCargoStorageOutput().remove(cargo);
        }
    }
    try {
        Thread.sleep(16);
    } catch (InterruptedException e) {
        throw new RuntimeException(e);
    }
}

    public void stopThread() {
//        this.running = false;
        this.interrupt();
    }
}
