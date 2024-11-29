package com.example.backend.chat.dtos;

import lombok.Data;

@Data
public class MessageRequest {
    private Long senderId;
    private String text;
}
