package com.upskill.smart.driver;

import com.upskill.smart.driver.dto.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

//    @PostMapping("/assign")
//    public Long assignDriver(@RequestBody OrderPlacedEvent orderPlacedEvent){
//        return driverService.assignDriver(orderPlacedEvent);
//    }

}
