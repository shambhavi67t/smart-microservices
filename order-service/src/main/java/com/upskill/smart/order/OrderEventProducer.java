package com.upskill.smart.order;

import com.upskill.smart.kafka.events.OrderPickedUpEvent;
import com.upskill.smart.kafka.events.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class OrderEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventProducer.class);

    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    private final KafkaTemplate<String, OrderPickedUpEvent> kafkaTemplate2;

    public void sendOrderPlacedEvent(Order savedOrder) {
        try {

            CompletableFuture<SendResult<String, OrderPlacedEvent>> orderPlacedEvent =
                    kafkaTemplate.send(TOPIC, String.valueOf(savedOrder.getId()),
                            new OrderPlacedEvent(savedOrder.getId(), savedOrder.getPickupLat(), savedOrder.getPickupLng()));

            orderPlacedEvent
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Order event published. Topic: {}, Partition: {}, Offset: {}",
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        } else {
                            log.error("Failed to publish order event", ex);
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendOrderPickedUpEvent(OrderPickedUpEvent orderPickedUpEvent) {

        try {
            CompletableFuture<SendResult<String, OrderPickedUpEvent>> orderPlacedEventCompletableFuture =
                    kafkaTemplate2.send(TOPIC, String.valueOf(orderPickedUpEvent.orderId()),
                            orderPickedUpEvent);

            orderPlacedEventCompletableFuture
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Order event published. Topic: {}, Partition: {}, Offset: {}",
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        } else {
                            log.error("Failed to publish order event", ex);
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
