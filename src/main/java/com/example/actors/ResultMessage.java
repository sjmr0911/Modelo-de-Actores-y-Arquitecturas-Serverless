package com.example.actors;

import java.io.Serializable;

public class ResultMessage implements Serializable {
    public final Object result;

    public ResultMessage(Object result) {
        this.result = result;
    }

    // Getter para el resultado
    public Object getResult() {
        return result;
    }
}
