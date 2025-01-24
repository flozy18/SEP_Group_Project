package com.example.backend.chat.websocket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor  // Fügt einen no-args Konstruktor hinzu
@AllArgsConstructor // Fügt einen Konstruktor für alle Felder hinzu
@JsonIgnoreProperties(ignoreUnknown = true)

public class WebSocketMessage {

    @JsonProperty("action")
    private String action;

    @JsonProperty("chatId")
    private String chatId;

    @JsonProperty("sender")
    private String sender;

    @JsonProperty("messageId")
    private String messageId;

    @JsonProperty("text")
    private String text;

}

