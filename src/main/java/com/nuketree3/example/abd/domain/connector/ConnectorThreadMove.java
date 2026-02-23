package com.nuketree3.example.abd.domain.connector;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.enums.CargoStatus;
import com.nuketree3.example.abd.simulation.SimulationClock;
import com.nuketree3.example.abd.view.cargo.CargoVisualManager;

import java.util.concurrent.ConcurrentMap;


public class ConnectorThreadMove extends Thread {
//    private volatile boolean running = true;
    private final SimulationClock clock;
    private final Connector connector;

    public ConnectorThreadMove(SimulationClock clock, Connector connector) {
        this.clock = clock;
        this.connector = connector;
    }

    public void run() {
        System.out.println("Starting connector thread");
        while (!clock.isPaused() && !Thread.currentThread().isInterrupted()) {
            //System.out.println("connector thread started");
//            try{
//                clock.awaitNextTick();
                move();
//            }
//            catch (InterruptedException e) {
//                Thread.currentThread().interrupt();
//                break;
//            }
        }
    }

//    private void move(){
//        while (!connector.getCargosPositions().isEmpty()) {
//            System.out.println("moving");
//
//            int iterations = 0;
//            int size = connector.getCargosPositions().size();
//
//            while (iterations < size) {
//                Cargo cargoInConnector = connector.getCargosPositions().get(iterations);
////            for (Cargo cargoInConnector : connector.getCargosPositions()) {
////                Cargo cargoInConnector = cargoWithPos.keySet().iterator().next();
//                double distance = cargoInConnector.getSpeedOnConnector();
//                cargoInConnector.setPositionOnConnector(cargoInConnector.getPositionOnConnector() + distance);
//                //cargoInConnector.updatePosition();
//                System.out.println(cargoInConnector.getName() + " " + cargoInConnector.getPositionOnConnector());
//                if(cargoInConnector.getPositionOnConnector() >= 1.0){
//                    connector.getCargosPositions().remove(cargoInConnector);
//                    cargoInConnector.setStatus(CargoStatus.FINISHED);
//                    connector.getEnd().getCargoStorageInput().merge(cargoInConnector, 1, Integer::sum);
////                    if(connector.getEnd().getCargoStorageInput().get(cargoInConnector) != null){
////                        connector.getEnd().getCargoStorageInput().put(cargoInConnector, connector.getEnd().getCargoStorageInput().get(cargoInConnector) + 1);
////                    }else{
////                        connector.getEnd().getCargoStorageInput().put(cargoInConnector, 1);
////                    }
//                    size--;
//                }else{
//                    iterations++;
//                }
//                // Небольшая пауза для плавной анимации
//                try {
//                    Thread.sleep(16); // ~60 FPS
//                } catch (InterruptedException e) {
//                    break;
//                }
//            }
//
////            for(ConcurrentMap<Cargo, Double> cargoWithPos : connector.getCargosPositions()){
////
////
////                Cargo cargoInConnector = cargoWithPos.keySet().iterator().next();
////                double distance = cargoInConnector.getSpeedOnConnector()*(tickInterval/1000.0);
////                cargoInConnector.setPositionOnConnector(cargoInConnector.getPositionOnConnector() + distance);
////                System.out.println(cargoInConnector.getName() + " " + cargoInConnector.getPositionOnConnector());
////                if(cargoInConnector.getPositionOnConnector() >= 1.0){
////                    connector.getCargosPositions().remove(cargoWithPos);
////                    cargoInConnector.setStatus(CargoStatus.FINISHED);
////                    connector.getEnd().getCargoStorageInput().put(cargoInConnector, connector.getEnd().getCargoStorageInput().get(cargoInConnector) + 1);
////                }
////            }
//        }
//    }

    private void move(){
        while (!connector.getCargosPositions().isEmpty()) {
            System.out.println("moving");

            int iterations = 0;
            int size = connector.getCargosPositions().size();

            while (iterations < size) {
                Cargo cargoInConnector = connector.getCargosPositions().get(iterations);
                double distance = cargoInConnector.getSpeedOnConnector();
                cargoInConnector.setPositionOnConnector(cargoInConnector.getPositionOnConnector() + distance);

                System.out.println(cargoInConnector.getName() + " " + cargoInConnector.getPositionOnConnector());

                if(cargoInConnector.getPositionOnConnector() >= 1.0){
                    connector.getCargosPositions().remove(cargoInConnector);
                    cargoInConnector.setStatus(CargoStatus.FINISHED);
                    connector.getEnd().getCargoStorageInput().merge(cargoInConnector, 1, Integer::sum);

                    double travelTime = 1.0 / cargoInConnector.getSpeedOnConnector();

                    size--;
                }else{
                    iterations++;
                }

                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    public void stopThread() {
//        this.running = false;
        this.interrupt();
    }
}
