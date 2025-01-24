package com.example.backend.chat.controllers;

import com.example.backend.chat.dtos.ChatDto;
import com.example.backend.chat.dtos.ChatRequest;
import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.services.ChatService;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chats")
@CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    @Autowired
    private ChatService chatService;
    @Autowired
    private UserAccountRepository userAccountRepository;

    @GetMapping
    public ResponseEntity<List<ChatDto>> getAllChats(@RequestParam Long userId) {
        List<ChatDto> chatDtos = chatService.getAllChatsByUserId(userId);
        return ResponseEntity.ok(chatDtos);
    }

    @PostMapping("/{chatId}/messages")
    public ResponseEntity<Message> sendMessage(@PathVariable Long chatId,
                                               @RequestBody MessageRequest messageRequest) {
        Message message = chatService.sendMessage(chatId, messageRequest);
        return ResponseEntity.ok(message);
    }

    // Neuen Chat erstellen
    @PostMapping
    public ResponseEntity<ChatDto> createChat(@RequestBody ChatRequest chatRequest) {
        // Chat erstellen
        Chat chat = chatService.createChat(chatRequest);

        // Aktuellen Benutzer abrufen (angenommen, der erste Teilnehmer in der Liste ist der Ersteller)
        UserAccount user = userAccountRepository.findById(chat.getParticipants().get(0).getId())
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));

        // ChatDto mit dem aktuellen Benutzer erstellen
        ChatDto chatDto = new ChatDto(chat, user);

        return ResponseEntity.ok(chatDto);
    }

    // Nachrichten eines Chats abrufen
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<Message>> getMessagesByChatId(@PathVariable Long chatId) {
        List<Message> messages = chatService.getMessagesByChatId(chatId);
        return ResponseEntity.ok(messages);
    }

    // Nachricht bearbeiten
    @PutMapping("/{chatId}/messages/{messageId}")
    public ResponseEntity<Message> editMessage(@PathVariable Long messageId, @RequestBody MessageRequest messageRequest) {
        Message message = chatService.getMessageById(messageId);
        if (message.isRead()) {
            throw new RuntimeException("Nachricht wurde bereits gelesen und kann nicht bearbeitet werden.");
        }
        return ResponseEntity.ok(chatService.editMessage(messageId, messageRequest));
    }

    // Nachricht löschen
    @DeleteMapping("/{chatId}/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        chatService.deleteMessage(messageId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{chatId}/messages/{messageId}/read")
    public ResponseEntity<Void> markMessageAsRead( @PathVariable Long chatId,
                                                   @PathVariable Long messageId,
                                                   @RequestParam Long userId) {
        chatService.markMessageAsRead(chatId, messageId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{chatId}/unread-messages")
    public ResponseEntity<List<Message>> getUnreadMessages(
            @PathVariable Long chatId,
            @RequestParam Long userId) {
        List<Message> unreadMessages = chatService.getUnreadMessages(chatId, userId);
        return ResponseEntity.ok(unreadMessages);
    }


}
