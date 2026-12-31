package com.upskill.smart.kafka.events;


public record UpdateDriverLocationRequest(
        Long driverId,
        Double latitude,
        Double longitude) {
}