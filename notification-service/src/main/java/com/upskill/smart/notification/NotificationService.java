package com.upskill.smart.notification;

import com.upskill.smart.kafka.events.OrderPickedUpEvent;
import com.upskill.smart.kafka.events.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@KafkaListener(topics = "order-events")
public class NotificationService {

    @KafkaHandler
    public void notifyOrderPlacedEvent(OrderPlacedEvent orderPlacedEvent) {
        log.info("Order Placed : {} ",orderPlacedEvent.orderId());
    }

    @KafkaHandler
    public void notifyOrderPickUp(OrderPickedUpEvent req) {
        log.info("Order Picked Up : {}",req.orderId());
    }
}
