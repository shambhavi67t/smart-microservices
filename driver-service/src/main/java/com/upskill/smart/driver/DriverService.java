package com.upskill.smart.driver;

import com.upskill.smart.kafka.events.DriverAssignedEvent;
import com.upskill.smart.kafka.events.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;

    private final DriverEventsProducer driverEventsProducer;

    @KafkaListener(topics = "order-events")
    public void assignDriver(OrderPlacedEvent orderPlacedEvent) {
        log.info("Order Placed Event Received for Order : "+orderPlacedEvent.orderId());
        Optional<Driver> optionalDriver = findNearestAvailableDriver(orderPlacedEvent.pickupLatitude(), orderPlacedEvent.pickupLongitude());

        Driver driver = optionalDriver.orElseThrow(() -> new RuntimeException("No available driver found"));
        driver.setIsAvailable(false);
        driverRepository.save(driver);

        driverEventsProducer.sendDriverAssignedEvent(new DriverAssignedEvent(driver.getId(), orderPlacedEvent.orderId()));

        System.out.println("Driver Id : "+driver.getId()+ " Name : "+driver.getName()+" assigned for order ID : "+orderPlacedEvent.orderId());
    }

    private Optional<Driver> findNearestAvailableDriver(Double pickupLat, Double pickupLng) {
        List<Driver> availableDrivers = driverRepository.findByIsAvailableTrue();

        return availableDrivers.stream()
                .min(Comparator.comparingDouble(driver ->
                        Math.sqrt(
                                Math.pow(driver.getLatitude() - pickupLat, 2) +
                                        Math.pow(driver.getLongitude() - pickupLng, 2)
                        )));
    }

    public void updateLocation(Long driverId, Double lat, Double lon) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        driver.setLatitude(lat);
        driver.setLongitude(lon);

        //publishDriverLocation(driverId, lat, lon);
        driverRepository.save(driver);
    }

    public void updateAvailability(Long driverId, Boolean isAvailable) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        driver.setIsAvailable(isAvailable);

        driverRepository.save(driver);
    }
}
