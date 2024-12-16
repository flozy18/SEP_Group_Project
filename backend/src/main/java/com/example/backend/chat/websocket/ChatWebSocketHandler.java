package com.example.backend.chat.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        System.out.println("Nachricht erhalten in Session: " + "(" + session.getId() + ")" + message.getPayload());
        String payload = message.getPayload();
        WebSocketMessage receivedMessage = objectMapper.readValue(payload, WebSocketMessage.class);
        broadcast(new TextMessage(objectMapper.writeValueAsString(receivedMessage)));
    }

    private void broadcast(TextMessage message) {
        // message wird an alle Clients gesendet
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(message);
                } catch (IOException e) {
                    e.printStackTrace(); // Fehlerbehandlung
                }
            }
        }
    }

    public void sendMessageToAll(String messageContent) throws Exception {
        TextMessage message = new TextMessage(messageContent);
        for (WebSocketSession session : sessions) {
            session.sendMessage(message);
        }
    }
}