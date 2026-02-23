package com.copmap.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

/**
 * Simple mock notification service that listens to Redis "alerts" channel
 * and logs a pretend email / FCM notification.
 */
@Service
public class NotificationService implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String payload = message.getBody() != null ? new String(message.getBody()) : "<empty>";
        log.info("Received alert notification via Redis: {}", payload);
        System.out.println("Mock email/FCM sent for alert: " + payload);
    }
}

