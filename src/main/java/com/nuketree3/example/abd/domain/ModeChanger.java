package com.nuketree3.example.abd.domain;

import com.nuketree3.example.abd.enums.Mode;
import lombok.Data;

@Data
public class ModeChanger {
    private Mode mode;

    public ModeChanger(Mode mode) {
        this.mode = mode;
    }
}
