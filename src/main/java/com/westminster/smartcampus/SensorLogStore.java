package com.westminster.smartcampus.store;

import com.westminster.smartcampus.model.SensorLogReading;

import java.util.*;

public class SensorLogStore {

    // sensorId → list of readings
    public static Map<String, List<SensorLogReading>> logDB = new HashMap<>();
}