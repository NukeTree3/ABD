package com.nuketree3.example.abd.producerinterfaces;

import com.nuketree3.example.abd.enums.Roles;
import javafx.scene.paint.Color;

public interface ProductionRole {
    void executeRole();
    Color getRoleColor();
    Roles getRoleName();
}
