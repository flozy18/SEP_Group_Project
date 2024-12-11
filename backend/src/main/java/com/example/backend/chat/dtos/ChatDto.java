package com.example.backend.chat.dtos;

import com.example.backend.chat.ChatType;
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

    public ChatDto(Chat chat, UserAccount currentUser) {
        this.id = chat.getId();
        this.type = chat.getType().toString();
        this.participants = chat.getParticipants().stream()
                .map(UserAccount::getUsername)
                .collect(Collectors.toList());

        // Dynamischer Name für Einzelchat
        if (chat.getType().equals(ChatType.SINGLE) && chat.getParticipants().size() == 2) {
            UserAccount otherParticipant = chat.getParticipants().stream()
                    .filter(participant -> !participant.getId().equals(currentUser.getId())) // Filtere den aktuellen Benutzer aus
                    .findFirst()
                    .orElse(null);
            this.name = "Einzelchat mit " + (otherParticipant != null ? otherParticipant.getUsername() : "Unbekannt");
        } else {
            // Name für Gruppenchats oder Standard
            this.name = chat.getName();
        }
    }
}
