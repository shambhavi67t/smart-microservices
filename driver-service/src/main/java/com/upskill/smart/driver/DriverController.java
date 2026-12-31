package com.upskill.smart.driver;

import com.upskill.smart.kafka.events.UpdateDriverLocationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

//    @PostMapping("/assign")
//    public Long assignDriver(@RequestBody OrderPlacedEvent orderPlacedEvent){
//        return driverService.assignDriver(orderPlacedEvent);
//    }

    @PatchMapping("/location")
    public String updateLocation(@RequestBody UpdateDriverLocationRequest request) {
        driverService.updateLocation(
                request.driverId(),
                request.latitude(),
                request.longitude());
        log.info("Location Updated");
        return "Location Updated";
    }


    @PatchMapping("{driverId}/availability")
    public String updateAvailability(
            @PathVariable Long driverId,
            @RequestParam Boolean isAvailable
    ) {
        driverService.updateAvailability(driverId, isAvailable);
        log.info("Availability updated");
        return "Availability updated";
    }
}
