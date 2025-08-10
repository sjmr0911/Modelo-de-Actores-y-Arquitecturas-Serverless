package com.example.actors;

import java.io.Serializable;

public class WorkMessage implements Serializable {
    public final String task;
    public final Object payload;

    public WorkMessage(String task, Object payload) {
        this.task = task;
        this.payload = payload;
    }
}
