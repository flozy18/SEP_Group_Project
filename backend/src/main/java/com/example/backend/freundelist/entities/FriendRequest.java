package com.example.backend.freundelist.entities;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Optional;

@Entity
@Setter
@Getter
public class FriendRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private UserAccount sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private UserAccount receiver;
    @Enumerated(EnumType.STRING)
    private RequestStatus status;
    private LocalDateTime createdDate;

}


