package com.example.backend.user.entities;

import com.example.backend.user.entities.enums.Status;
import com.example.backend.user.entities.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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
    @OneToOne
    @JoinColumn(name = "user_profile_id", referencedColumnName = "id", nullable = false)
    private UserProfile userProfile;
}
