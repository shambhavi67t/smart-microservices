package com.upskill.smart.driver;

import com.upskill.smart.driver.dto.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;

    public Long assignDriver(OrderPlacedEvent orderPlacedEvent) {
        Optional<Driver> optionalDriver = findNearestAvailableDriver(orderPlacedEvent.getPickupLatitude(), orderPlacedEvent.getPickupLongitude());

        Driver driver = optionalDriver.orElseThrow(() -> new RuntimeException("No available driver found"));
        driver.setIsAvailable(false);
        driverRepository.save(driver);

        System.out.println("Driver Id : "+driver.getId()+ " Name : "+driver.getName()+" assigned for order ID : "+orderPlacedEvent.getOrderId());
        return driver.getId();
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
}
