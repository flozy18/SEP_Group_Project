package com.example.backend.chat.dtos;

import lombok.Data;

import java.util.List;


@Data
public class ChatRequest {
    private Long chatId;
    private String name;
    private List<MessageRequest> messages;
}
