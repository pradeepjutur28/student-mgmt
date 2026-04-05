package com.example.studentmgmt.controller;

import com.example.studentmgmt.config.WebSocketEventListener;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/websocket/debug")
public class WebSocketDebugController {

    private final WebSocketEventListener webSocketEventListener;

    public WebSocketDebugController(WebSocketEventListener webSocketEventListener) {
        this.webSocketEventListener = webSocketEventListener;
    }

    /**
     * Get all WebSocket statistics including connection attempts, active sessions, and history
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getWebSocketStats() {
        return ResponseEntity.ok(webSocketEventListener.getWebSocketStats());
    }

    /**
     * Get only the connection history
     */
    @GetMapping("/history")
    public ResponseEntity<List<Map<String, Object>>> getConnectionHistory() {
        return ResponseEntity.ok(webSocketEventListener.getConnectionHistory());
    }

    /**
     * Get active sessions
     */
    @GetMapping("/sessions")
    public ResponseEntity<Map<String, String>> getActiveSessions() {
        return ResponseEntity.ok(webSocketEventListener.getActiveSessions());
    }

    /**
     * Get summary of connection attempts
     */
    @GetMapping("/attempts")
    public ResponseEntity<Map<String, Object>> getConnectionAttempts() {
        Map<String, Object> attempts = Map.of(
            "totalConnectionAttempts", webSocketEventListener.getTotalConnectionAttempts(),
            "totalSuccessfulConnections", webSocketEventListener.getTotalSuccessfulConnections(),
            "totalDisconnections", webSocketEventListener.getTotalDisconnections(),
            "activeConnections", webSocketEventListener.getActiveConnectionCount()
        );
        return ResponseEntity.ok(attempts);
    }
}
