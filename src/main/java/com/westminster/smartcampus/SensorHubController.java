package com.westminster.smartcampus;

import com.westminster.smartcampus.model.SensorDevice;
import com.westminster.smartcampus.store.RoomMemoryStore;
import com.westminster.smartcampus.store.SensorRegistryStore;
import com.westminster.smartcampus.common.ApiResponse;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Collection;
import java.util.stream.Collectors;

@Path("/sensors")
public class SensorHubController {

    // CREATE SENSOR
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerSensor(SensorDevice sensor) {

        // Validate ID
        if (sensor.getId() == null || sensor.getId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse<>("400 Bad Request", "Sensor ID is required", null))
                    .build();
        }

        // Duplicate check
        if (SensorRegistryStore.sensorDB.containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ApiResponse<>("409 Conflict", "Sensor with this ID already exists", null))
                    .build();
        }

        // Validate Room exists
        if (!RoomMemoryStore.roomDB.containsKey(sensor.getRoomId())) {
            return Response.status(422)
                    .entity(new ApiResponse<>("422 Unprocessable Entity", "Invalid roomId: Room does not exist", null))
                    .build();
        }

        // Store sensor
        SensorRegistryStore.sensorDB.put(sensor.getId(), sensor);

        // Link sensor to room
        RoomMemoryStore.roomDB.get(sensor.getRoomId())
                .getSensorIds()
                .add(sensor.getId());

        ApiResponse<SensorDevice> response =
                new ApiResponse<>("201 Created", "Sensor created successfully", sensor);

        return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();
    }

    // GET SENSORS (WITH FILTER)
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response fetchSensors(@QueryParam("type") String type) {

        Collection<SensorDevice> sensors;

        if (type == null || type.isEmpty()) {
            sensors = SensorRegistryStore.sensorDB.values();
        } else {
            sensors = SensorRegistryStore.sensorDB.values()
                    .stream()
                    .filter(sensor -> sensor.getType() != null &&
                            sensor.getType().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }

        ApiResponse<Collection<SensorDevice>> response =
                new ApiResponse<>("200 OK", "Sensors fetched successfully", sensors);

        return Response.ok(response).build();
    }

    // DELETE SENSOR
    @DELETE
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {

        SensorDevice sensor = SensorRegistryStore.sensorDB.get(sensorId);

        // Not found
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse<>("404 Not Found", "Sensor not found", null))
                    .build();
        }

        // Remove sensor from room mapping
        if (sensor.getRoomId() != null &&
                RoomMemoryStore.roomDB.containsKey(sensor.getRoomId())) {

            RoomMemoryStore.roomDB.get(sensor.getRoomId())
                    .getSensorIds()
                    .remove(sensorId);
        }

        // Delete sensor
        SensorRegistryStore.sensorDB.remove(sensorId);

        ApiResponse<String> response =
                new ApiResponse<>("200 OK", "Sensor deleted successfully", sensorId);

        return Response.ok(response).build();
    }
}