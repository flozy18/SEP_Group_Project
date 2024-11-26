package com.example.backend.chat;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long chatId;

    private Long senderId;

    private String text;

    private Long timestamp;

    private boolean isRead;

    // Getter und Setter
}
