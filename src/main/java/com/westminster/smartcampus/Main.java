package com.westminster.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.net.URI;

public class Main {

    public static void main(String[] args) {

        // Base API URL
        final String BASE_URI = "http://localhost:8080/api/v1/";

        // Resource configuration
        ResourceConfig config = new ResourceConfig();

        // Register Controllers
        config.register(com.westminster.smartcampus.ApiGatewayController.class);
        config.register(com.westminster.smartcampus.RoomCatalogController.class);
        config.register(com.westminster.smartcampus.SensorHubController.class);
        config.register(com.westminster.smartcampus.SensorReadingsController.class);

        // Register Filters
        config.register(com.westminster.smartcampus.filter.RequestLoggingFilter.class);

        // Start server
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create(BASE_URI),
                config
        );

        System.out.println("=======================================");
        System.out.println("Server running at: " + BASE_URI);
        System.out.println("=======================================");
    }
}