package com.example.backend.chat.services;

import com.example.backend.chat.ChatType;
import com.example.backend.chat.dtos.ChatRequest;
import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.repositories.ChatRepository;
import com.example.backend.chat.repositories.MessageRepository;
import com.example.backend.chat.websocket.ChatWebSocketHandler;
import com.example.backend.chat.websocket.WebSocketMessage;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.chat.dtos.ChatDto;

import com.example.backend.user.repositories.UserAccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public ChatService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;


    @Transactional (readOnly = true)
    public List<ChatDto> getAllChatsByUserId(Long userId) {
        UserAccount user = userAccountRepository.findUserAccountById(userId); //lade den aktuellen benutzer
        List<Chat> chats = chatRepository.findByParticipantsContaining(user); //finde alle Chats des Benutzers
        System.out.println("Geladene Chats für Benutzer: " + user.getUsername());
        for (Chat chat : chats) {
            System.out.println("Chat: " + chat.getId() + ", Name: " + chat.getName());
        }
        // Mappe die Chats zu DTOs und übergebe den aktuellen Benutzer
        return chats.stream()
                .map(chat -> new ChatDto(chat, user)) // Übergibt den aktuellen Benutzer
                .collect(Collectors.toList());
    }

    @Transactional
    // Methode zum Erstellen eines Chats
    public Chat createChat(ChatRequest chatRequest) {
        // Create new Chat
        Chat chat = new Chat();
        chat.setType(ChatType.valueOf(chatRequest.getType().toUpperCase()));

        // Teilnehmer laden
        List<UserAccount> participants = userAccountRepository.findAllById(chatRequest.getParticipants());
        chat.setParticipants(participants);

        // Dynamischer Name für Einzelchat
        if (chat.getType() == ChatType.SINGLE) {
            chat.setName(chatRequest.getName());
        } else {
            // Standardname für Gruppenchats
            chat.setName(chatRequest.getName());
        }
        return chatRepository.save(chat);
    }


    @Transactional
    // Nachrichten für einen Chat abrufen
    public List<Message> getMessagesByChatId(Long chatId) {
        return messageRepository.findByChatId(chatId);
    }


    // Nachricht senden
    @Transactional
    public Message sendMessage(Long chatId, MessageRequest messageRequest) {
        // Chat suchen
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new RuntimeException("Chat not found"));

        // Neue Nachricht erstellen und speichern
        Message newMessage = new Message();
        newMessage.setText(messageRequest.getText());
        newMessage.setSender(messageRequest.getSender());
        newMessage.setRead(false);
        newMessage.setChat(chat);

        // Nachricht in der Datenbank speichern
        Message savedMessage = messageRepository.save(newMessage);
        System.out.println("Gespeicherte Nachricht ID: " + savedMessage.getId()); // Debug


        // Nachricht nur an die Teilnehmer des aktuellen Chats senden
        try {
            // Umwandlung von Long in String für den WebSocket
            chatWebSocketHandler.sendMessageToChat(String.valueOf(chatId), new TextMessage(new ObjectMapper().writeValueAsString(savedMessage)));
        } catch (Exception e) {
        }

        return savedMessage;
    }


    @Transactional
    // Nachricht bearbeiten
    public Message editMessage(Long messageId, MessageRequest messageRequest) {
        Message message = messageRepository.findById(messageId).orElseThrow(() -> new RuntimeException());
        message.setText(messageRequest.getText());
        return messageRepository.save(message);
    }

    @Transactional
    public void deleteMessage(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException());

        System.out.println("Zu löschende Message ID: " + messageId);

        // Benachrichtigung über WebSocket
        try {
            WebSocketMessage deleteNotification = new WebSocketMessage();
            deleteNotification.setAction("deleteMessage");
            deleteNotification.setMessageId(String.valueOf(messageId));
            deleteNotification.setChatId(String.valueOf(message.getChat().getId()));

            chatWebSocketHandler.sendMessageToChat(
                    String.valueOf(message.getChat().getId()),
                    new TextMessage(new ObjectMapper().writeValueAsString(deleteNotification))
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        messageRepository.deleteById(messageId);
    }


    @Transactional
    public void markMessageAsRead(Long chatId, Long messageId, Long userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Nachricht nicht gefunden"));

        if (!message.getReadBy().contains(userId)) {
            message.getReadBy().add(userId);
            message.setRead(true);
            messageRepository.save(message);
        }
    }

    @Transactional(readOnly = true)
    public Message getMessageById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Nachricht nicht gefunden"));
    }

    @Transactional(readOnly = true)
    public List<Message> getUnreadMessages(Long chatId, Long userId) {
        return messageRepository.findByChatId(chatId).stream()
                .filter(message -> !message.getReadBy().contains(userId))
                .collect(Collectors.toList());
    }


}
