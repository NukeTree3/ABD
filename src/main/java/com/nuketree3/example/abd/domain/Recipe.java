package com.nuketree3.example.abd.domain;

import com.nuketree3.example.abd.domain.cargo.Cargo;
import lombok.Data;

import java.util.HashMap;
import java.util.List;

@Data
public class Recipe {
    private int id;
    private String name;
    private String description;
    private int timeToCraftInMilSeconds;
    private HashMap<Cargo, Integer> input;
    private HashMap<Cargo, Integer> output;
}
