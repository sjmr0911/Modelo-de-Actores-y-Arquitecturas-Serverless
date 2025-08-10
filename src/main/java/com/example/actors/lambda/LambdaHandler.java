package com.example.actors.lambda;

import java.util.Map;
import java.util.concurrent.TimeoutException;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.example.actors.ResultMessage;
import com.example.actors.SupervisorActor;
import com.example.actors.WorkMessage;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import akka.actor.Props;
import akka.pattern.AskTimeoutException;
import akka.pattern.Patterns;
import scala.concurrent.Await;
import scala.concurrent.Future;
import scala.concurrent.duration.Duration;

public class LambdaHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    private static final ActorSystem system = ActorSystem.create("actor-system");
    private static final ActorRef supervisor = system.actorOf(Props.create(SupervisorActor.class), "supervisor");

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> input, Context context) {

        String task = (String) input.get("task");
        Object payload = input.get("payload");

        WorkMessage work = new WorkMessage(task, payload);

        try {
            Future<Object> future = Patterns.ask(supervisor, work, 5000);
            // Aquí Await.result puede lanzar TimeoutException e InterruptedException
            ResultMessage result = (ResultMessage) Await.result(future, Duration.create("5 seconds"));

            return Map.of("result", result.result);

        } catch (AskTimeoutException e) {
            return Map.of("error", "Ask timeout: " + e.getMessage());
        } catch (TimeoutException e) {
            return Map.of("error", "Timeout: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();  // Buena práctica para restaurar el estado de interrupción
            return Map.of("error", "Interrupted: " + e.getMessage());
        } catch (ClassCastException e) {
            return Map.of("error", "Casting error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Map.of("error", "Illegal state or argument: " + e.getMessage());
        }
    }
}
