package com.ecommerce.userservice.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventListener {

    private static final Logger logger = LoggerFactory.getLogger(KafkaEventListener.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "product-created", groupId = "user-service-group")
    public void handleProductCreated(JsonNode productEvent) {
        try {
            logger.info("🔥 KAFKA EVENT RECEIVED in User Service: Product created");
            logger.info("📦 Product Details: {}", productEvent.toString());

            // Handle different possible field names
            String productName = null;
            if (productEvent.has("name")) {
                productName = productEvent.get("name").asText();
            } else if (productEvent.has("productName")) {
                productName = productEvent.get("productName").asText();
            }

            logger.info("📧 Notifying users about new product: {}", productName != null ? productName : "Unknown Product");
            logger.info("✅ User Service processed product creation successfully");

        } catch (Exception e) {
            logger.error("❌ Error processing product-created event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "welcome-offer", groupId = "user-service-group")
    public void handleWelcomeOffer(JsonNode offerEvent) {
        try {
            logger.info("🔥 KAFKA EVENT RECEIVED in User Service: Welcome offer");
            logger.info("🎁 Offer Details: {}", offerEvent.toString());

            // Handle different possible field structures
            String message = null;
            String userId = null;
            String timestamp = null;

            if (offerEvent.has("message")) {
                message = offerEvent.get("message").asText();
            }
            if (offerEvent.has("userId")) {
                userId = offerEvent.get("userId").asText();
            }
            if (offerEvent.has("userEmail")) {
                userId = offerEvent.get("userEmail").asText();
            }
            if (offerEvent.has("timestamp")) {
                timestamp = offerEvent.get("timestamp").asText();
            }

            logger.info("📧 Processing welcome offer");
            logger.info("🎯 Message: {}", message != null ? message : "Welcome offer");
            logger.info("👤 User: {}", userId != null ? userId : "new-user");
            logger.info("⏰ Timestamp: {}", timestamp != null ? timestamp : "now");
            logger.info("✅ User Service processed welcome offer successfully");

        } catch (Exception e) {
            logger.error("❌ Error processing welcome-offer event: {}", e.getMessage());
            logger.error("Full event: {}", offerEvent.toString());
        }
    }
}