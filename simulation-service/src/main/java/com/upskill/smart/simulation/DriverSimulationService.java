package com.upskill.smart.simulation;

import com.upskill.smart.kafka.events.DriverSimulationRequest;
import com.upskill.smart.kafka.events.UpdateDriverLocationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class DriverSimulationService {

    private final WebClient.Builder webClientBuilder;

    @Async
    public void simulateDriverMovement(DriverSimulationRequest req) {

        double step = 0.001;

        double newLat = req.startLat();
        double newLng = req.startLng();

        double targetLat = req.destinationLat();
        double targetLng = req.destinationLng();

        while (!isNear(newLat, newLng, targetLat, targetLng)) {

            double dLat = targetLat - newLat;
            double dLng = targetLng - newLng;

            double distance = Math.sqrt(dLat * dLat + dLng * dLng);

            if (distance < step) {
                newLat = targetLat;
                newLng = targetLng;
            } else {
                newLat += (dLat / distance) * step;
                newLng += (dLng / distance) * step;
            }

            System.out.println(newLat + "," + newLng);

            updateDriverLocation(req.driverId(), newLat, newLng);

//            try {
//                Thread.sleep(1000);
//            } catch (InterruptedException e) {
//                Thread.currentThread().interrupt();
//            }
        }

        System.out.println("🚗 Driver reached destination");

        updateOrderStatus(req.orderId());
        updateAvailability(req.driverId(), true);
    }

    private boolean isNear(double lat1, double lng1, double lat2, double lng2) {
        double threshold = 0.0005;
        return Math.abs(lat1 - lat2) < threshold &&
                Math.abs(lng1 - lng2) < threshold;
    }

    public void updateDriverLocation(Long driverId, Double lat, Double lng) {

        WebClient client = webClientBuilder.build();

        client.patch()
                .uri("http://driver-service/drivers" + "/location")
                .bodyValue(new UpdateDriverLocationRequest(driverId, lat, lng))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    private void updateOrderStatus(Long orderId) {

        WebClient client = webClientBuilder.build();

        client.patch()
                .uri("http://order-service/orders"+"/{id}/deliver", orderId)
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();
    }

    public void updateAvailability(Long driverId, boolean isAvailable) {

        WebClient client = webClientBuilder.build();

        client.patch()
                .uri(uriBuilder ->
                        uriBuilder
                                .scheme("http")
                                .host("driver-service")
                                .path("/drivers/{driverId}/availability")
                                .queryParam("isAvailable", isAvailable)
                                .build(driverId))
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();
    }
}
