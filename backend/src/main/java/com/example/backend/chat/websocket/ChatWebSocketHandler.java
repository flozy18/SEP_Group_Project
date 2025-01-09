package com.example.backend.chat.websocket;

import com.example.backend.chat.services.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

import static java.lang.Long.valueOf;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ObjectMapper objectMapper;
    private final ChatService chatService;

    @Autowired
    public ChatWebSocketHandler(ObjectMapper objectMapper, ChatService chatService) {
        this.objectMapper = objectMapper;
        this.chatService = chatService;
    }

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
        String payload = message.getPayload();

        try {
            WebSocketMessage receivedMessage = objectMapper.readValue(payload, WebSocketMessage.class);

            // Wenn die Nachricht die Aktion "subscribe" ist, speichern wir die Chat-ID in der Session
            if ("subscribe".equals(receivedMessage.getAction())) {
                String chatId = receivedMessage.getChatId();
                session.getAttributes().put("chatId", chatId); // Speichern der Chat-ID in den Session-Attributen
                System.out.println("Benutzer ist Chat " + chatId + " beigetreten");
            }

            // Weitere Logik für "newMessage"
            if ("newMessage".equals(receivedMessage.getAction())) {
                sendMessageToChat(receivedMessage.getChatId(), new TextMessage(objectMapper.writeValueAsString(receivedMessage)));
            }

            // Neue Logik für "markRead"
            if ("markRead".equals(receivedMessage.getAction())) {
                // Nachricht direkt als gelesen markieren, wenn der Chat geöffnet ist
                Long messageId = Long.valueOf(receivedMessage.getMessageId());
                Long userId = Long.valueOf(receivedMessage.getSenderId());

                // Nachricht als gelesen markieren
                chatService.markMessageAsRead(userId, messageId);
            }

            if("deleteMessage".equals(receivedMessage.getAction())) {
                chatService.deleteMessage(Long.valueOf(receivedMessage.getMessageId()));

            }


        } catch (Exception e) {
            e.printStackTrace();
            session.sendMessage(new TextMessage("Fehler beim Verarbeiten der Nachricht: " + e.getMessage()));
        }
    }

    public void sendMessageToChat(String chatId, TextMessage message) throws IOException {
        // Hole alle Sessions mit der entsprechenden Chat-ID
        for (WebSocketSession session : sessions) {
            String sessionChatId = (String) session.getAttributes().get("chatId");

            // Sende Nachricht nur an die Sessions, die dem entsprechenden Chat beigetreten sind
            if (session.isOpen() && sessionChatId != null && sessionChatId.equals(chatId)) {
                session.sendMessage(message);
            }
        }
    }
}
