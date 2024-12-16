package com.example.backend.chat.websocket;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {

    @JsonProperty("action")
    private String action;
    @JsonProperty("chatId")
    private String chatId;
    @JsonProperty("senderId")
    private String senderId;
}
