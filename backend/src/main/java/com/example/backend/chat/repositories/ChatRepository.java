package com.example.backend.chat.repositories;

import com.example.backend.chat.entities.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRepository extends JpaRepository<Chat, Long> {
}
