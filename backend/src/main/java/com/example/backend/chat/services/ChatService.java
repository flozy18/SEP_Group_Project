package com.example.backend.chat.services;

import com.example.backend.chat.dtos.MessageRequest;
import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.entities.Message;
import com.example.backend.chat.repositories.ChatRepository;
import com.example.backend.chat.repositories.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

    public List<Chat> getAllChats() {
        return chatRepository.findAll();
    }

    public List<Message> getMessagesByChatId(Long chatId) {
        return messageRepository.findByChatId(chatId);
    }

    public Message sendMessage(Long chatId, MessageRequest messageRequest) {
        Message message = new Message();
        message.setChatId(chatId);
        message.setSenderId(messageRequest.getSenderId());
        message.setText(messageRequest.getText());
        message.setTimestamp(System.currentTimeMillis());
        return messageRepository.save(message);
    }



    public Message editMessage(Long messageId, MessageRequest messageRequest) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setText(messageRequest.getText());
        return messageRepository.save(message);
    }

    public void deleteMessage(Long messageId) {
        messageRepository.deleteById(messageId);
    }

    // Neue Methode zum Erstellen eines Chats
    public Chat createChat(String name) {
        Chat chat = new Chat();
        chat.setName(name);
        return chatRepository.save(chat);
    }
}