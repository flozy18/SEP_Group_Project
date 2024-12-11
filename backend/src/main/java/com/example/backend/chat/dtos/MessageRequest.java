package com.example.backend.chat.dtos;

import lombok.Data;

@Data
public class MessageRequest {
    private String text;
    private String sender;
}
