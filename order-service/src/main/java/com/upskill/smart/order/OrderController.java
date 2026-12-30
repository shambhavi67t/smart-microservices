package com.upskill.smart.order;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    // //////////////////////////////////////////////////////////////////////////////////////////////
    //APIs for Simulating Order Picked up and Order delivered Behaviour
    @PatchMapping("/{orderId}/pickup")
    public ResponseEntity<Order> markOrderAsPickedUp(@PathVariable Long orderId){
        Order order = orderService.markOrderAsPickedUp(orderId);
        return ResponseEntity.ok(order);
    }
}
