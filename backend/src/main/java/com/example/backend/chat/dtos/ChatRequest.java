package com.example.backend.chat.dtos;

import com.example.backend.chat.ChatType;
import lombok.Data;

import java.util.List;


@Data
public class ChatRequest {
    private String name;
    private String type; // "single" oder "group"
    private List<Long> participants;

}
