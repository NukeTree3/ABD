package com.nuketree3.example.abd.domain.producer;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.enums.CargoStatus;
import com.nuketree3.example.abd.enums.ProducerStatus;
import com.nuketree3.example.abd.simulation.SimulationClock;

import java.util.HashMap;
import java.util.Timer;
import java.util.concurrent.TimeUnit;

public class ProducerThread extends Thread {
    private volatile boolean running = true;
    private final SimulationClock clock;
    private final Producer producer;
    private int craftCooldown = 0;

    public ProducerThread(SimulationClock clock, Producer producer) {
        this.clock = clock;
        this.producer = producer;

    }

    public void run() {
        System.out.println("Producer thread started");
        while (!clock.isPaused() && !Thread.currentThread().isInterrupted()) {
//            try {
                //clock.awaitNextTick();
                if (craftCooldown > 0) {
                    craftCooldown--;
                    continue;
                }

                if (canCraft()) {
                    try {
                        producer.setStatus(ProducerStatus.Crafting);
                        craft();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    craftCooldown = 5; // 5 тактов задержки
                }
                producer.setStatus(ProducerStatus.Waiting);
//
//            } catch (InterruptedException e) {
//                break;
//            }
        }
    }

    private void craft() throws InterruptedException {
        System.out.println("crafting!");
        TimeUnit.MILLISECONDS.sleep(producer.getRecipes().getTimeToCraftInMilSeconds());
        for(Cargo cargo : producer.getRecipes().getInput().keySet()){
            producer.getCargoStorageInput().put(cargo, producer.getCargoStorageInput().get(cargo) - producer.getRecipes().getInput().get(cargo));
        }
        for(Cargo cargo : producer.getRecipes().getOutput().keySet()){
            cargo.setStatus(CargoStatus.WAITING);
            producer.getCargoStorageOutput().put(cargo, producer.getRecipes().getOutput().get(cargo));
        }
    }

    private boolean canCraft(){
        if(!producer.getCargoStorageInput().isEmpty()){
            //System.out.println("crafting?");
            for(Cargo cargo : producer.getRecipes().getInput().keySet()){
                if(producer.getCargoStorageInput().get(cargo) < producer.getRecipes().getInput().get(cargo)){
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public void stopThread() {
        this.running = false;
        this.interrupt();
    }
}
