package com.example.backend.chat.dtos;

import com.example.backend.chat.entities.Chat;
import com.example.backend.user.entities.UserAccount;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class ChatDto {
    private Long id;
    private String name;
    private String type;
    private List<String> participants; // Nur Benutzernamen

    public ChatDto(Chat chat) {
        this.id = chat.getId();
        this.name = chat.getName();
        this.type = chat.getType().toString();
        this.participants = chat.getParticipants().stream()
                .map(UserAccount::getUsername)
                .collect(Collectors.toList());
    }
}
