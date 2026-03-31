package com.ecommerce.userservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ProductEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ProductEventConsumer.class);

    @KafkaListener(topics = "product-created", groupId = "user-service-group")
    public void handleProductCreated(Object productData) {
        try {
            logger.info("🔥 KAFKA EVENT RECEIVED in User Service: Product created - {}", productData);
            logger.info("📧 Notifying users about new product availability");
            logger.info("✅ User Service processed product creation event");

        } catch (Exception e) {
            logger.error("❌ Error processing product created event in User Service", e);
        }
    }

    @KafkaListener(topics = "welcome-offer", groupId = "user-service-group")
    public void handleWelcomeOffer(Object offerData) {
        try {
            logger.info("🔥 KAFKA EVENT RECEIVED in User Service: Welcome offer - {}", offerData);
            logger.info("📧 Sending welcome email with offer to user");
            logger.info("✅ User Service processed welcome offer event");

        } catch (Exception e) {
            logger.error("❌ Error processing welcome offer event in User Service", e);
        }
    }
}