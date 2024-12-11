package com.example.backend.chat.services;

import com.example.backend.chat.ChatType;
import com.example.backend.chat.dtos.ChatRequest;
import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.repositories.ChatRepository;
import com.example.backend.chat.repositories.MessageRepository;
import com.example.backend.freundelist.repository.FriendRequestRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.chat.dtos.ChatDto;

import com.example.backend.user.repositories.UserAccountRepository;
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

    @Transactional (readOnly = true)
    // Alle Chats für einen Benutzer abrufen
    public List<ChatDto> getAllChatsByUserId(Long userId) {
        UserAccount user = userAccountRepository.findUserAccountById(userId); // Lade den UserAccount
        List<Chat> chats = chatRepository.findByParticipantsContaining(user); // Finde alle Chats des Benutzers

        // Mappe die Chats zu DTOs
        return chats.stream()
                .map(ChatDto::new)
                .collect(Collectors.toList());
    }


    // Methode zum Erstellen eines Chats
    public Chat createChat(ChatRequest chatRequest) {
        // Chat-Instanz erstellen
        Chat chat = new Chat();
        chat.setName(chatRequest.getName());
        chat.setType(ChatType.valueOf(chatRequest.getType().toUpperCase()));

        // Teilnehmer laden
        List<UserAccount> participants = userAccountRepository.findAllById(chatRequest.getParticipants());
        chat.setParticipants(participants);

        // Speichern des Chats
        Chat savedChat = chatRepository.save(chat);

        // Füge den neuen Chat zu den Chat-Listen der Teilnehmer hinzu
        for (UserAccount participant : participants) {
            participant.getChats().add(savedChat); // Chats des Benutzers aktualisieren
            userAccountRepository.save(participant); // Benutzer mit neuem Chat speichern
        }

      //  UserAccount creator = participants.get(0); // Hier nehmen wir den ersten Teilnehmer als Ersteller an (meist der Benutzer, der den Chat erstellt hat)

        return savedChat;
    }


    // Nachrichten für einen Chat abrufen
    public List<Message> getMessagesByChatId(Long chatId) {
        return messageRepository.findByChatId(chatId);
    }


    // Nachricht senden
    public Message sendMessage(Long chatId, MessageRequest messageRequest) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat nicht gefunden"));
        Message newMessage = new Message();
        newMessage.setText(messageRequest.getText());
        newMessage.setSender(messageRequest.getSender());
        newMessage.setTimestamp(LocalDateTime.now());
        newMessage.setRead(false);
        newMessage.setChat(chat);
        return messageRepository.save(newMessage);
    }

    // Nachricht bearbeiten
    public Message editMessage(Long messageId, MessageRequest messageRequest) {
        Message message = messageRepository.findById(messageId).orElseThrow(() -> new RuntimeException("Nachricht nicht gefunden"));
        message.setText(messageRequest.getText());
        return messageRepository.save(message);
    }

    // Nachricht löschen
    public void deleteMessage(Long messageId) {
        messageRepository.deleteById(messageId);
    }
}
