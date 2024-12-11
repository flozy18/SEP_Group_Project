package com.example.backend.chat.controllers;

import com.example.backend.chat.ChatType;
import com.example.backend.chat.dtos.ChatDto;
import com.example.backend.chat.dtos.ChatRequest;
import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.services.ChatService;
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

    @GetMapping
    public ResponseEntity<List<ChatDto>> getAllChats(@RequestParam Long userId) {
        List<ChatDto> chatDtos = chatService.getAllChatsByUserId(userId);
        return ResponseEntity.ok(chatDtos);
    }


    // Neuen Chat erstellen
    @PostMapping
    public ResponseEntity<ChatDto> createChat(@RequestBody ChatRequest chatRequest) {
        Chat chat = chatService.createChat(chatRequest);
        ChatDto chatDto = new ChatDto(chat);
        System.out.println(chatDto); // Debug-Ausgabe
        return ResponseEntity.ok(chatDto);
    }


    // Nachrichten eines Chats abrufen
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<Message>> getMessagesByChatId(@PathVariable Long chatId) {
        List<Message> messages = chatService.getMessagesByChatId(chatId);
        return ResponseEntity.ok(messages);
    }

    // Neue Nachricht senden
    @PostMapping("/{chatId}/messages")
    public ResponseEntity<Message> sendMessage(
            @PathVariable Long chatId,
            @RequestBody MessageRequest messageRequest
    ) {
        Message message = chatService.sendMessage(chatId, messageRequest);
        return ResponseEntity.ok(message);
    }
    // Nachricht bearbeiten
    @PutMapping("/messages/{messageId}")
    public ResponseEntity<Message> editMessage(@PathVariable Long messageId, @RequestBody MessageRequest messageRequest) {
        Message updatedMessage = chatService.editMessage(messageId, messageRequest);
        return ResponseEntity.ok(updatedMessage);
    }

    // Nachricht löschen
    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        chatService.deleteMessage(messageId);
        return ResponseEntity.noContent().build();
    }
}
