package com.ecoscooter.billing.listener;

import com.ecoscooter.billing.event.RentalStartedEvent;
import com.ecoscooter.billing.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalEventListener {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "rental-events", groupId = "${spring.kafka.consumer.group-id}")
    public void handleRentalStarted(String message) {
        try {
            log.info("Received Kafka message: {}", message);
            
            RentalStartedEvent event = objectMapper.readValue(message, RentalStartedEvent.class);
            log.info("Processing RentalStartedEvent for rental {}", event.rentalId());

            paymentService.createPayment(
                    event.rentalId(),
                    event.scooterId(),
                    event.userId()
            );

            log.info("Payment processed successfully for rental {}", event.rentalId());
        } catch (Exception e) {
            log.error("Error processing rental event: {}", e.getMessage(), e);
        }
    }
}

