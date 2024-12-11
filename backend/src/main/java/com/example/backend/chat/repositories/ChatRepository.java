package com.example.backend.chat.repositories;

import com.example.backend.chat.entities.Chat;
import com.example.backend.chat.ChatType;
import com.example.backend.user.entities.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    // Suche nach Chats, bei denen der Teilnehmer im Chat ist
    List<Chat> findByParticipantsContaining(UserAccount participant);

    // Suche nach Chats, bei denen der Teilnehmer und der Typ übereinstimmen
    List<Chat> findByParticipantsContainingAndType(UserAccount participant, ChatType type);
}
