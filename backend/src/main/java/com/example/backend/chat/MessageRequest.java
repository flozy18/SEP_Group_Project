package com.example.backend.chat;

import lombok.Data;

@Data
public class MessageRequest {
    private Long senderId;
    private String text;
}
