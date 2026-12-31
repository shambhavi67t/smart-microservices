package com.upskill.smart.kafka.events;

public record DriverSimulationRequest(
        Long orderId,
        Long driverId,
        Double startLat,
        Double startLng,
        Double destinationLat,
        Double destinationLng
) {
}