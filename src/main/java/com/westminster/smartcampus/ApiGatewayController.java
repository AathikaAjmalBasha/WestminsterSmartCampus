package com.westminster.smartcampus;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.LinkedHashMap;
import java.util.Map;


@Path("/")
public class ApiGatewayController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> fetchSystemOverview() {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("api_name", "Westminster Smart Campus API");
        response.put("version", "v1");
        response.put("status", "Running");

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("rooms", "/api/v1/rooms");
        endpoints.put("sensors", "/api/v1/sensors");

        response.put("available_endpoints", endpoints);

        return response;
    }
}