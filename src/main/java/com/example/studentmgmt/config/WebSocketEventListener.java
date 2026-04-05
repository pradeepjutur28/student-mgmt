package com.example.studentmgmt.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class WebSocketEventListener {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);
    private static final int MAX_HISTORY_SIZE = 100;
    
    private final ConcurrentHashMap<String, String> activeSessions = new ConcurrentHashMap<>();
    private final AtomicInteger connectionCount = new AtomicInteger(0);
    private final AtomicInteger totalConnectionAttempts = new AtomicInteger(0);
    private final AtomicInteger totalSuccessfulConnections = new AtomicInteger(0);
    private final AtomicInteger totalDisconnections = new AtomicInteger(0);
    private final List<Map<String, Object>> connectionHistory = Collections.synchronizedList(new ArrayList<>());

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        int attemptCount = totalConnectionAttempts.incrementAndGet();
        
        // Record connection attempt in history
        Map<String, Object> attemptRecord = new ConcurrentHashMap<>();
        attemptRecord.put("eventType", "CONNECTION_ATTEMPT");
        attemptRecord.put("sessionId", sessionId);
        attemptRecord.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        attemptRecord.put("headers", headerAccessor.toNativeHeaderMap());
        addToHistory(attemptRecord);
        
        logger.info("========== WebSocket Connection Attempt ==========");
        logger.info("Session ID: {}", sessionId);
        logger.info("Total Connection Attempts: {}", attemptCount);
        logger.debug("Headers: {}", headerAccessor.toNativeHeaderMap());
        logger.debug("Message Type: {}", headerAccessor.getMessageType());
        logger.debug("Command: {}", headerAccessor.getCommand());
        logger.info("==================================================");
    }

    @EventListener
    public void handleWebSocketConnectedListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        activeSessions.put(sessionId, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        int count = connectionCount.incrementAndGet();
        int successCount = totalSuccessfulConnections.incrementAndGet();
        
        // Record successful connection in history
        Map<String, Object> connectedRecord = new ConcurrentHashMap<>();
        connectedRecord.put("eventType", "CONNECTED");
        connectedRecord.put("sessionId", sessionId);
        connectedRecord.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        connectedRecord.put("activeConnections", count);
        addToHistory(connectedRecord);
        
        logger.info("========== WebSocket Connected Successfully ==========");
        logger.info("Session ID: {}", sessionId);
        logger.info("Active Connections: {}", count);
        logger.info("Total Successful Connections: {}", successCount);
        logger.debug("All Active Sessions: {}", activeSessions.keySet());
        logger.info("======================================================");
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        activeSessions.remove(sessionId);
        int count = connectionCount.decrementAndGet();
        int disconnectCount = totalDisconnections.incrementAndGet();
        
        // Record disconnection in history
        Map<String, Object> disconnectRecord = new ConcurrentHashMap<>();
        disconnectRecord.put("eventType", "DISCONNECTED");
        disconnectRecord.put("sessionId", sessionId);
        disconnectRecord.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        disconnectRecord.put("closeStatus", event.getCloseStatus() != null ? event.getCloseStatus().toString() : "N/A");
        disconnectRecord.put("activeConnections", count);
        addToHistory(disconnectRecord);
        
        logger.info("========== WebSocket Disconnected ==========");
        logger.info("Session ID: {}", sessionId);
        logger.info("Close Status: {}", event.getCloseStatus());
        logger.info("Active Connections: {}", count);
        logger.info("Total Disconnections: {}", disconnectCount);
        logger.debug("Remaining Active Sessions: {}", activeSessions.keySet());
        logger.info("=============================================");
    }

    @EventListener
    public void handleWebSocketSubscribeListener(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String destination = headerAccessor.getDestination();
        
        // Record subscription in history
        Map<String, Object> subscribeRecord = new ConcurrentHashMap<>();
        subscribeRecord.put("eventType", "SUBSCRIBED");
        subscribeRecord.put("sessionId", sessionId);
        subscribeRecord.put("destination", destination);
        subscribeRecord.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        addToHistory(subscribeRecord);
        
        logger.info("========== WebSocket Subscription ==========");
        logger.info("Session ID: {} subscribed to: {}", sessionId, destination);
        logger.debug("Subscription ID: {}", headerAccessor.getSubscriptionId());
        logger.info("=============================================");
    }

    @EventListener
    public void handleWebSocketUnsubscribeListener(SessionUnsubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        
        // Record unsubscription in history
        Map<String, Object> unsubscribeRecord = new ConcurrentHashMap<>();
        unsubscribeRecord.put("eventType", "UNSUBSCRIBED");
        unsubscribeRecord.put("sessionId", sessionId);
        unsubscribeRecord.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        addToHistory(unsubscribeRecord);
        
        logger.info("========== WebSocket Unsubscription ==========");
        logger.info("Session ID: {} unsubscribed", sessionId);
        logger.debug("Subscription ID: {}", headerAccessor.getSubscriptionId());
        logger.info("===============================================");
    }

    private void addToHistory(Map<String, Object> record) {
        connectionHistory.add(record);
        // Keep history size limited
        while (connectionHistory.size() > MAX_HISTORY_SIZE) {
            connectionHistory.remove(0);
        }
    }

    // Public methods to access statistics
    public int getActiveConnectionCount() {
        return connectionCount.get();
    }

    public int getTotalConnectionAttempts() {
        return totalConnectionAttempts.get();
    }

    public int getTotalSuccessfulConnections() {
        return totalSuccessfulConnections.get();
    }

    public int getTotalDisconnections() {
        return totalDisconnections.get();
    }

    public ConcurrentHashMap<String, String> getActiveSessions() {
        return new ConcurrentHashMap<>(activeSessions);
    }

    public List<Map<String, Object>> getConnectionHistory() {
        return new ArrayList<>(connectionHistory);
    }

    public Map<String, Object> getWebSocketStats() {
        Map<String, Object> stats = new ConcurrentHashMap<>();
        stats.put("activeConnections", connectionCount.get());
        stats.put("totalConnectionAttempts", totalConnectionAttempts.get());
        stats.put("totalSuccessfulConnections", totalSuccessfulConnections.get());
        stats.put("totalDisconnections", totalDisconnections.get());
        stats.put("activeSessions", new ArrayList<>(activeSessions.keySet()));
        stats.put("connectionHistory", new ArrayList<>(connectionHistory));
        stats.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return stats;
    }
}
