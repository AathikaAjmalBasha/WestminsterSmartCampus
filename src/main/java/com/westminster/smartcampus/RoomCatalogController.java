package com.westminster.smartcampus;

import com.westminster.smartcampus.model.CampusRoom;
import com.westminster.smartcampus.store.RoomMemoryStore;
import com.westminster.smartcampus.common.ApiResponse;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Collection;

@Path("/rooms")
public class RoomCatalogController {

    // GET all rooms
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response fetchAllRooms() {

        Collection<CampusRoom> rooms = RoomMemoryStore.roomDB.values();

        ApiResponse<Collection<CampusRoom>> response =
                new ApiResponse<>("200 OK", "Rooms fetched successfully", rooms);

        return Response.ok(response).build();
    }

    // POST create room
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(CampusRoom room) {

        if (room.getId() == null || room.getId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse<>("400 Bad Request", "Room ID is required", null))
                    .build();
        }

        // Duplicate check
        if (RoomMemoryStore.roomDB.containsKey(room.getId())) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "409 Conflict",
                            "Room with this ID already exists",
                            null
                    );

            return Response.status(Response.Status.CONFLICT)
                    .entity(response)
                    .build();
        }

        RoomMemoryStore.roomDB.put(room.getId(), room);

        ApiResponse<CampusRoom> response =
                new ApiResponse<>("201 Created", "Room created successfully", room);

        return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();
    }

    // GET room by ID
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response fetchRoomById(@PathParam("roomId") String roomId) {

        CampusRoom room = RoomMemoryStore.roomDB.get(roomId);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse<>("404 Not Found", "Room not found", null))
                    .build();
        }

        ApiResponse<CampusRoom> response =
                new ApiResponse<>("200 OK", "Room fetched successfully", room);

        return Response.ok(response).build();
    }

    // DELETE room
    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response removeRoom(@PathParam("roomId") String roomId) {

        CampusRoom room = RoomMemoryStore.roomDB.get(roomId);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse<>("404 Not Found", "Room not found", null))
                    .build();
        }

        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "409 Conflict",
                            "Room cannot be deleted. Sensors are still assigned.",
                            null
                    );

            return Response.status(Response.Status.CONFLICT)
                    .entity(response)
                    .build();
        }
        RoomMemoryStore.roomDB.remove(roomId);

        ApiResponse<String> response =
                new ApiResponse<>("200 OK", "Room deleted successfully", roomId);

        return Response.ok(response).build();
    }
}