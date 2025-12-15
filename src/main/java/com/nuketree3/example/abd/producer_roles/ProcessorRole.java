package com.nuketree3.example.abd.producer_roles;

import com.nuketree3.example.abd.enums.Roles;
import com.nuketree3.example.abd.producerinterfaces.ProductionRole;
import javafx.scene.paint.Color;
import lombok.Setter;

@Setter
public class ProcessorRole implements ProductionRole {

    private Color color;

    public ProcessorRole(){
        color = Color.GREEN;
    }

    @Override
    public void executeRole() {

    }

    @Override
    public Color getRoleColor() {
        return color;
    }

    @Override
    public Roles getRoleName() {
        return Roles.PROCESSOR;
    }
}
