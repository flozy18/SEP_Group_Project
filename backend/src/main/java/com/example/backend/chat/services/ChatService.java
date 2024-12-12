package com.example.backend.chat.services;

import com.example.backend.chat.ChatType;
import com.example.backend.chat.dtos.ChatRequest;
import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.repositories.ChatRepository;
import com.example.backend.chat.repositories.MessageRepository;
import com.example.backend.chat.websocket.ChatWebSocketHandler;
import com.example.backend.freundelist.repository.FriendRequestRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.chat.dtos.ChatDto;

import com.example.backend.user.repositories.UserAccountRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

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
        //chat.setName(chatRequest.getName());
        chat.setType(ChatType.valueOf(chatRequest.getType().toUpperCase()));

        // Teilnehmer laden
        List<UserAccount> participants = userAccountRepository.findAllById(chatRequest.getParticipants());
        chat.setParticipants(participants);

        // Dynamischer Name für Einzelchat
        if (chat.getType() == ChatType.SINGLE && participants.size() == 2) {
            UserAccount creator = participants.get(0); // Erster Teilnehmer
            UserAccount otherParticipant = participants.get(1).equals(creator) ? participants.get(0) : participants.get(1);
            chat.setName("Einzelchat mit " + otherParticipant.getUsername());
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
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));

        // Neue Nachricht erstellen und speichern
        Message newMessage = new Message();
        newMessage.setText(messageRequest.getText());
        newMessage.setSender(messageRequest.getSender());
        newMessage.setTimestamp(LocalDateTime.now());
        newMessage.setRead(false);
        newMessage.setChat(chat);

        // Nachricht in der Datenbank speichern
        Message savedMessage = messageRepository.save(newMessage);

        // Nachricht an alle Teilnehmer des Chats senden
        try {
            chatWebSocketHandler.sendMessageToAll(savedMessage.getText());  // Nachricht senden
        } catch (Exception e) {
            // Fehlerbehandlung falls das Senden an WebSocket fehlschlägt
            System.err.println("Error sending message via WebSocket: " + e.getMessage());
        }

        return savedMessage;
    }

    @Transactional
    // Nachricht bearbeiten
    public Message editMessage(Long messageId, MessageRequest messageRequest) {
        Message message = messageRepository.findById(messageId).orElseThrow(() -> new RuntimeException("Nachricht nicht gefunden"));
        message.setText(messageRequest.getText());
        return messageRepository.save(message);
    }

    @Transactional
    // Nachricht löschen
    public void deleteMessage(Long messageId) {
        messageRepository.deleteById(messageId);
    }

    @Transactional
    public void markMessageAsRead(Long messageId, Long currentUserId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Nachricht nicht gefunden"));

        // Überprüfen, ob die Nachricht vom anderen Benutzer stammt
        if (message.getSender().equals(currentUserId)) {
            throw new IllegalArgumentException("Nachricht kann nicht als gelesen markiert werden, da sie vom aktuellen Benutzer gesendet wurde.");
        }

        // Nachricht als gelesen markieren
        if (!message.isRead()) {
            message.setRead(true);
            messageRepository.save(message);
        }
    }



}
