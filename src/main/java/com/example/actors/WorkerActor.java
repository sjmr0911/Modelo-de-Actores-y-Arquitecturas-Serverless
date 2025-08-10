package com.example.actors;

import java.util.List;

import akka.actor.AbstractActor;

public class WorkerActor extends AbstractActor {

    @Override
    public Receive createReceive() {
        return receiveBuilder()
            .match(WorkMessage.class, work -> {
                if ("fail".equals(work.task)) {
                    throw new RuntimeException("Error intencional");
                }
                Object result = process(work.task, work.payload);
                getSender().tell(new ResultMessage(result), getSelf());
            })
            .build();
    }

    private Object process(String task, Object payload) {
        return switch (task) {
            case "sum" -> {
                if (!(payload instanceof List<?>)) {
                    yield "Payload no es una lista";
                }
                List<?> rawList = (List<?>) payload;

                boolean allIntegers = rawList.stream().allMatch(e -> e instanceof Integer);
                if (!allIntegers) {
                    yield "Lista contiene elementos no enteros";
                }

                @SuppressWarnings("unchecked")
                List<Integer> nums = (List<Integer>) rawList;

                int sum = nums.stream().mapToInt(Integer::intValue).sum();
                yield sum;
            }
            case "uppercase" -> {
                String str = (String) payload;
                yield str.toUpperCase();
            }
            default -> "Tarea desconocida";
        };
    }
}
