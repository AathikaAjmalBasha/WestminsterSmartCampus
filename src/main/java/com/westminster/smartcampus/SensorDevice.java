package com.westminster.smartcampus.model;

public class SensorDevice {

    private String id;
    private String type;
    private String status;
    private double currentValue;
    private String roomId;

    // Optional enhancement (safe)
    private String unit; // e.g., Celsius, ppm

    public SensorDevice() {}

    public SensorDevice(String id, String type, String status, double currentValue, String roomId, String unit) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.currentValue = currentValue;
        this.roomId = roomId;
        this.unit = unit;
    }

    // Getters & Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(double currentValue) {
        this.currentValue = currentValue;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}