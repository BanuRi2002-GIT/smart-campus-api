package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import java.net.URI;

public class Main {
    // Note: base URI includes /api/v1 here directly
    public static final String BASE_URI = "http://0.0.0.0:8080/api/v1/";

    public static void main(String[] args) throws Exception {
        AppConfig config = new AppConfig();

        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
            URI.create(BASE_URI),
            config,
            false
        );

        server.start();

        System.out.println("=== Server Running ===");
        System.out.println("Rooms:   http://localhost:8080/api/v1/rooms");
        System.out.println("Sensors: http://localhost:8080/api/v1/sensors");
        System.out.println("Press ENTER to stop...");
        System.in.read();
        server.shutdownNow();
    }
}