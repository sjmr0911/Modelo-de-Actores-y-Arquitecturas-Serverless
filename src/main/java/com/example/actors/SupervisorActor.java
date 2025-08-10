package com.example.actors;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.actor.Props;
import akka.actor.OneForOneStrategy;
import akka.actor.SupervisorStrategy;
import akka.japi.pf.DeciderBuilder;
import scala.concurrent.duration.Duration;

import java.util.ArrayList;
import java.util.List;

import static akka.actor.SupervisorStrategy.restart;

public class SupervisorActor extends AbstractActor {

    private final List<ActorRef> workers = new ArrayList<>();

    @Override
    public SupervisorStrategy supervisorStrategy() {
        return new OneForOneStrategy(
                10,
                Duration.create("1 minute"),
                DeciderBuilder
                        .match(RuntimeException.class, e -> restart())
                        .matchAny(o -> SupervisorStrategy.escalate())
                        .build()
        );
    }

    @Override
    public void preStart() {
        for (int i = 0; i < 5; i++) {
            ActorRef worker = getContext().actorOf(Props.create(WorkerActor.class), "worker" + i);
            workers.add(worker);
        }
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(WorkMessage.class, work -> {
                    int index = (int) (Math.random() * workers.size());
                    workers.get(index).forward(work, getContext());
                })
                .build();
    }
}
