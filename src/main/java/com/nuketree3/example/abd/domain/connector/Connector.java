package com.nuketree3.example.abd.domain.connector;


import com.nuketree3.example.abd.domain.cargo.Cargo;
import com.nuketree3.example.abd.domain.producer.Producer;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

@Data
public class Connector {
    private Producer start;
    private Producer end;
    private int concurrentCapacity;
//    private List<ConcurrentMap<Cargo, Double>> cargosPositions;
    private List<Cargo> cargosPositions;
    private double movementSpeed ;

    public Connector(){
        cargosPositions = new ArrayList<>();
    }
}
