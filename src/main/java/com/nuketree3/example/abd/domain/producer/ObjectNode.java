package com.nuketree3.example.abd.domain.producer;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import lombok.Data;

import java.util.concurrent.ConcurrentHashMap;

@Data
public abstract class ObjectNode {
    protected String id;
    protected String name;
//    protected ConcurrentHashMap<Cargo, Integer> input;
//    protected ConcurrentHashMap<Cargo, Integer> output;

}
