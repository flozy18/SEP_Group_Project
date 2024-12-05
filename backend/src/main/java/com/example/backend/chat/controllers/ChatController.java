package com.example.backend.chat.controllers;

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
    public ResponseEntity<List<Chat>> getChats() {
        return ResponseEntity.ok(chatService.getAllChats());
    }


    @PostMapping
    public ResponseEntity<Chat> createChat(@RequestBody ChatRequest chatRequest) {
        Chat newChat = chatService.createChat(chatRequest.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(newChat);
    }


    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Long chatId) {
        return ResponseEntity.ok(chatService.getMessagesByChatId(chatId));
    }

    @PostMapping("/{chatId}/messages")
    public ResponseEntity<Message> sendMessage(@PathVariable Long chatId, @RequestBody MessageRequest messageRequest) {
        return ResponseEntity.ok(chatService.sendMessage(chatId, messageRequest));
    }


    @PutMapping("/messages/{messageId}")
    public ResponseEntity<Message> editMessage(@PathVariable Long messageId, @RequestBody MessageRequest messageRequest) {
        return ResponseEntity.ok(chatService.editMessage(messageId, messageRequest));
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        chatService.deleteMessage(messageId);
        return ResponseEntity.noContent().build();
    }
}
