package com.example.backend.user.entities;

import com.example.backend.chat.entities.Chat;
import com.example.backend.freundelist.entities.FriendRequest;
import com.example.backend.user.entities.enums.Status;
import com.example.backend.user.entities.enums.Role;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
public abstract class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String securityCode;
    @Enumerated(EnumType.STRING) //so kann Role in DB gespeichert werden
    private Role role;
    @Enumerated(EnumType.STRING)
    private Status status;
    private byte[] profilePicture;

    @OneToOne(mappedBy = "userAccount", cascade = CascadeType.ALL)
    private UserProfile userProfile;

    // für Chat
    @ManyToMany(mappedBy = "participants")
    @JsonBackReference
    private List<Chat> chats = new ArrayList<>();

    // Friendlist
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "friendships",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private List<UserAccount> friends = new ArrayList<>();

    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL)
    private List<FriendRequest> sentRequests = new ArrayList<>();

    @OneToMany(mappedBy = "receiver", fetch = FetchType.EAGER)
    private List<FriendRequest> receivedRequests = new ArrayList<>();

    private boolean isFriendListPublic;


}
