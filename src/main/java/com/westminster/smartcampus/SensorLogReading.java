package com.westminster.smartcampus.model;

public class SensorLogReading {

    private String id;
    private long timestamp;
    private double value;

    // optional enhancement
    private String source; // manual / system

    public SensorLogReading() {}

    public SensorLogReading(String id, long timestamp, double value, String source) {
        this.id = id;
        this.timestamp = timestamp;
        this.value = value;
        this.source = source;
    }



    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}