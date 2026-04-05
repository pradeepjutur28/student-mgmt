package com.example.studentmgmt.service;

import com.example.studentmgmt.dto.StudentDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class WebSocketNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketNotificationService.class);
    
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
        logger.info("WebSocketNotificationService initialized");
    }

    public void notifyStudentSaved(StudentDTO student) {
        String destination = "/topic/notifications";
        Map<String, Object> payload = Map.of(
                "event", "STUDENT_SAVED",
                "student", student,
                "timestamp", LocalDateTime.now().toString()
        );
        
        logger.info("========== Sending WebSocket Message ==========");
        logger.info("Destination: {}", destination);
        logger.info("Event Type: STUDENT_SAVED");
        logger.info("Student ID: {}", student.getId());
        logger.debug("Full Payload: {}", payload);
        
        try {
            messagingTemplate.convertAndSend(destination, payload);
            logger.info("Message sent successfully to {}", destination);
        } catch (Exception e) {
            logger.error("Failed to send WebSocket message: {}", e.getMessage(), e);
        }
        logger.info("================================================");
    }
}
