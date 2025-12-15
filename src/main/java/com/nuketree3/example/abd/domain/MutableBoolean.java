package com.nuketree3.example.abd.domain;

import lombok.Data;

@Data
public class MutableBoolean {
    private Boolean value;
    public MutableBoolean(Boolean value) {
        this.value = value;
    }
}
