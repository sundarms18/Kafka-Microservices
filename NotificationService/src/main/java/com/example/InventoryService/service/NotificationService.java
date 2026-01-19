package com.example.InventoryService.service;

import com.example.InventoryService.dto.OrderEvent;
import com.example.InventoryService.entity.Notification;
import com.example.InventoryService.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public void processOrderNotification(OrderEvent orderEvent) {
        log.info("\n=== Notification Service: New Order ===");
        log.info("Order ID: {}", orderEvent.getOrderId());
        log.info("Customer ID: {}", orderEvent.getCustomerId());
        log.info("Total Amount: ${}", orderEvent.getTotalAmount());

        // Create notification record
        String notificationId = "NOTIF-" + UUID.randomUUID().toString().substring(0,
                8).toUpperCase();

        Notification notification = new Notification();
        notification.setNotificationId(notificationId);
        notification.setOrderId(orderEvent.getOrderId());
        notification.setCustomerId(orderEvent.getCustomerId());
        notification.setType("ORDER_CONFIRMATION");
        notification.setSent(true);
        notification.setTimestamp(LocalDateTime.now());

        // Save notification
        notificationRepository.save(notification);

        // Send email notification
        sendEmail(orderEvent);

        // Send SMS notification
        sendSMS(orderEvent);

        log.info("Notification Service: Notifications sent successfully");
        log.info("=======================================\n");
    }

    private void sendEmail(OrderEvent orderEvent) {
        log.info("\n=== Sending Email Notification ===");
        log.info("To: customer-{}@example.com", orderEvent.getCustomerId());
        log.info("Subject: Order Confirmation - {}", orderEvent.getOrderId());

        String emailBody = String.format(""" 
            Dear Customer, 
             
            Your order %s has been received! 
             
            Order Details: 
            - Total Amount: $%s 
            - Items: %d 
            - Status: %s 
             
            We'll notify you once your order is shipped. 
             
            Thank you for shopping with us! 
            """,
                orderEvent.getOrderId(),
                orderEvent.getTotalAmount(),
                orderEvent.getItems().size(),
                orderEvent.getStatus()
        );

        log.info("Body:\n{}", emailBody);
        log.info("=====================================\n");
    }

    private void sendSMS(OrderEvent orderEvent) {
        log.info("\n=== Sending SMS Notification ===");
        log.info("Phone: +1-555-{}", orderEvent.getCustomerId());

        String smsMessage = String.format(
                "Your order %s for $%s has been confirmed. Thank you!",
                orderEvent.getOrderId(),
                orderEvent.getTotalAmount()
        );

        log.info("Message: {}", smsMessage);
        log.info("===================================\n");
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<Notification> getNotificationsByOrderId(String orderId) {
        return notificationRepository.findByOrderId(orderId);
    }
}

