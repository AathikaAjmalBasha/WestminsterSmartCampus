package com.westminster.smartcampus.model;

import java.util.ArrayList;
import java.util.List;

public class CampusRoom {

    private String id;              // Unique identifier
    private String name;            // Room name
    private int capacity;           // Max capacity

    private List<String> sensorIds = new ArrayList<>();

    // Optional extra field (safe uniqueness)
    private String zone;   // e.g., "Block A"

    // Default constructor (REQUIRED)
    public CampusRoom() {}

    // Parameterized constructor
    public CampusRoom(String id, String name, int capacity, String zone) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.zone = zone;
    }

    // Getters & Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<String> getSensorIds() {
        return sensorIds;
    }

    public void setSensorIds(List<String> sensorIds) {
        this.sensorIds = sensorIds;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }
}