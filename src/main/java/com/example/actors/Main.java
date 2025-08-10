package com.example.actors;

import java.util.concurrent.CompletionStage;

import akka.actor.typed.ActorSystem;
import akka.actor.typed.javadsl.Behaviors;
import akka.http.javadsl.Http;
import akka.http.javadsl.ServerBinding;
import akka.http.javadsl.model.HttpResponse;
import akka.http.javadsl.server.AllDirectives;
import akka.http.javadsl.server.Route;
import akka.stream.Materializer;
import akka.stream.SystemMaterializer;

public class Main extends AllDirectives {

    public static void main(String[] args) throws Exception {
        ActorSystem<Void> system = ActorSystem.create(Behaviors.empty(), "HttpServer");

        Main app = new Main();

        Materializer materializer = SystemMaterializer.get(system).materializer();

        Http http = Http.get(system);

        Route route = app.createRoute();

        CompletionStage<ServerBinding> binding = http.newServerAt("0.0.0.0", 8080).bind(route);

        System.out.println("Servidor Akka HTTP corriendo en http://localhost:8080/\nPresiona ENTER para detener...");

        System.in.read();

        binding
            .thenCompose(ServerBinding::unbind)
            .thenAccept(unbound -> system.terminate());
    }

    private Route createRoute() {
        return concat(
            pathSingleSlash(() ->
                get(() ->
                    complete(HttpResponse.create().withEntity("¡Hola desde Akka HTTP!"))
                )
            )
        );
    }
}
