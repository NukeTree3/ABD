package com.nuketree3.example.abd.add;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.domain.producer.Producer;

public class TMOCalculators {
    public static double erlangB(double lambda, double mu, int capacity) {
        double rho = lambda / mu;

        double sum = 0.0;
        for (int i = 0; i <= capacity; i++) {
            sum += Math.pow(rho, i) / factorial(i);
        }

        double numerator = Math.pow(rho, capacity) / factorial(capacity);
        return numerator / sum;
    }

    private static double factorial(int n) {
        double result = 1.0;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    public static CapacityOptimizationResult calculateOptimalCapacity(
            double arrivalRate,
            double serviceRate,
            int currentCapacity,
            double targetBlockingProb) {

        CapacityOptimizationResult result = new CapacityOptimizationResult();
        result.setArrivalRate(arrivalRate);
        result.setServiceRate(serviceRate);
        result.setCurrentCapacity(currentCapacity);
        result.setTargetBlockingProbability(targetBlockingProb);

        double currentProb = erlangB(arrivalRate, serviceRate, currentCapacity);
        result.setCurrentBlockingProbability(currentProb);

        int recommendedCapacity = currentCapacity;
        double blockingProb = currentProb;

        while (blockingProb > targetBlockingProb) {
            recommendedCapacity++;
            blockingProb = erlangB(arrivalRate, serviceRate, recommendedCapacity);
        }

        result.setRecommendedCapacity(recommendedCapacity);

        double improvement = ((currentProb - targetBlockingProb) / currentProb) * 100;
        result.setImprovementPercentage(Math.max(0, improvement));

        return result;
    }

    public static SpeedOptimizationResult calculateOptimalSpeed(
            Connector connector,
            Producer producer,
            double costPerSpeedUnit,
            double penaltyPerDelayUnit,
            int simulationSteps) {

        SpeedOptimizationResult result = new SpeedOptimizationResult();
        result.setCurrentSpeed(connector.getMovementSpeed());
        result.setCostPerSpeedUnit(costPerSpeedUnit);
        result.setPenaltyPerDelayUnit(penaltyPerDelayUnit);

        double minSpeed = 0.1;
        double maxSpeed = 5.0;
        double step = 0.1;

        double optimalSpeed = minSpeed;
        double minTotalCost = Double.MAX_VALUE;
        double currentCost = Double.MAX_VALUE;

        double originalSpeed = connector.getMovementSpeed();

        for (double speed = minSpeed; speed <= maxSpeed; speed += step) {
            connector.setMovementSpeed(speed);

            double avgWaitingTime = simulateWaitingTime(
                    connector, producer, simulationSteps);

            double speedCost = speed * costPerSpeedUnit;
            double delayCost = avgWaitingTime * penaltyPerDelayUnit;
            double totalCost = speedCost + delayCost;

            if (Math.abs(speed - originalSpeed) < step / 2) {
                currentCost = totalCost;
                result.setCurrentCost(currentCost);
            }

            if (totalCost < minTotalCost) {
                minTotalCost = totalCost;
                optimalSpeed = speed;
            }
        }

        connector.setMovementSpeed(originalSpeed);

        result.setOptimalSpeed(optimalSpeed);
        result.setOptimalCost(minTotalCost);

        if (currentCost > 0) {
            double reduction = ((currentCost - minTotalCost) / currentCost) * 100;
            result.setCostReductionPercentage(Math.max(0, reduction));
        }

        return result;
    }

    private static double simulateWaitingTime(Connector connector,
                                              Producer producer,
                                              int steps) {
        double totalWaitingTime = 0;
        int processedCount = 0;

        for (int i = 0; i < steps; i++) {
            if (!connector.getCargosPositions().isEmpty()) {
                double waitingTime = 1.0 / connector.getMovementSpeed();
                totalWaitingTime += waitingTime;
                processedCount++;
            }

            if (!producer.getCargoStorageOutput().isEmpty() &&
                    connector.getCargosPositions().size() < connector.getConcurrentCapacity()) {
                for (Cargo cargo : producer.getCargoStorageOutput().keySet()) {
                    if (producer.getCargoStorageOutput().get(cargo) > 0) {
                        connector.getCargosPositions().add(cargo);
                        producer.getCargoStorageOutput().put(cargo,
                                producer.getCargoStorageOutput().get(cargo) - 1);
                        break;
                    }
                }
            }
        }

        return processedCount > 0 ? totalWaitingTime / processedCount : 0;
    }
}