package com.example.backend.chat.controllers;

import com.example.backend.chat.ChatType;
import com.example.backend.chat.dtos.ChatDto;
import com.example.backend.chat.dtos.ChatRequest;
import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.services.ChatService;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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

        System.out.println(chatDto); // Debug-Ausgabe
        return ResponseEntity.ok(chatDto);
    }



    // Nachrichten eines Chats abrufen
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<Message>> getMessagesByChatId(@PathVariable Long chatId) {
        List<Message> messages = chatService.getMessagesByChatId(chatId);
        return ResponseEntity.ok(messages);
    }

    // Nachricht senden
    @PostMapping("/{chatId}/messages")
    public ResponseEntity<Message> sendMessage(
            @PathVariable Long chatId,
            @RequestBody MessageRequest messageRequest
    ) {
        // Nachricht senden
        Message message = chatService.sendMessage(chatId, messageRequest);
        return ResponseEntity.ok(message);
    }

    // Nachricht bearbeiten
    @PutMapping("/{chatId}/messages/{messageId}")
    public ResponseEntity<Message> editMessage(@PathVariable Long messageId, @RequestBody MessageRequest messageRequest) {
        Message updatedMessage = chatService.editMessage(messageId, messageRequest);
        return ResponseEntity.ok(updatedMessage);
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
        chatService.markMessageAsRead(messageId, userId);
        return ResponseEntity.noContent().build();
    }

}
