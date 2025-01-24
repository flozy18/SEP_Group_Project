package com.example.backend.chat.entities;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Data
@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String text;

    private Long sender;

    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    @JsonBackReference
    private Chat chat;

    private boolean read;

    private LocalDateTime timestamp;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Long> readBy = new ArrayList<>(); // Liste der IDs der Benutzer, die die Nachricht gelesen haben

}
