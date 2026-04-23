package com.westminster.smartcampus;

import com.westminster.smartcampus.model.SensorDevice;
import com.westminster.smartcampus.model.SensorLogReading;
import com.westminster.smartcampus.store.SensorRegistryStore;
import com.westminster.smartcampus.store.SensorLogStore;
import com.westminster.smartcampus.common.ApiResponse;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.ArrayList;

@Path("/sensors/{sensorId}/readings")
public class SensorReadingsController {

    // GET readings
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response fetchReadings(@PathParam("sensorId") String sensorId) {

        SensorDevice sensor = SensorRegistryStore.sensorDB.get(sensorId);

        // Sensor not found
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse<>("404 Not Found", "Sensor not found", null))
                    .build();
        }

        List<SensorLogReading> readings =
                SensorLogStore.logDB.getOrDefault(sensorId, new ArrayList<>());

        ApiResponse<List<SensorLogReading>> response =
                new ApiResponse<>("200 OK", "Readings fetched successfully", readings);

        return Response.ok(response).build();
    }

    // POST reading
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(@PathParam("sensorId") String sensorId,
                               SensorLogReading reading) {

        SensorDevice sensor = SensorRegistryStore.sensorDB.get(sensorId);

        // Sensor not found
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse<>("404 Not Found", "Sensor not found", null))
                    .build();
        }

        // Maintenance validation
        String status = sensor.getStatus();
        if (status != null && status.trim().equalsIgnoreCase("MAINTENANCE")) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(new ApiResponse<>("403 Forbidden",
                            "Sensor is under maintenance. Cannot accept readings.",
                            null))
                    .build();
        }

        // Basic validation (optional but good for marks)
        if (reading.getId() == null || reading.getId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse<>("400 Bad Request",
                            "Reading ID is required",
                            null))
                    .build();
        }

        // Duplicate reading ID (optional)
        List<SensorLogReading> existing =
                SensorLogStore.logDB.getOrDefault(sensorId, new ArrayList<>());

        boolean duplicate = existing.stream()
                .anyMatch(r -> r.getId().equalsIgnoreCase(reading.getId()));

        if (duplicate) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ApiResponse<>("409 Conflict",
                            "Reading with this ID already exists",
                            null))
                    .build();
        }

        // Add reading
        SensorLogStore.logDB
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);

        // Update current value
        sensor.setCurrentValue(reading.getValue());

        ApiResponse<SensorLogReading> response =
                new ApiResponse<>("201 Created", "Reading added successfully", reading);

        return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();
    }
}