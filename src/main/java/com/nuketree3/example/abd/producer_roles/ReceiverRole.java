package com.nuketree3.example.abd.producer_roles;

import com.nuketree3.example.abd.domain.connector.Connector;
import com.nuketree3.example.abd.enums.Roles;
import com.nuketree3.example.abd.producerinterfaces.ProductionRole;
import javafx.scene.paint.Color;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
public class ReceiverRole implements ProductionRole {

    private Color color;
    private List<Connector> inputConnections;

    public ReceiverRole(){
        color = Color.YELLOW;
        inputConnections = new ArrayList<>();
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
        return Roles.RECEIVER;
    }
}
