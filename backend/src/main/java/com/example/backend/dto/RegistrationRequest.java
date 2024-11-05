package com.example.backend.dto;

import com.example.backend.user.Gender;
import com.example.backend.user.Role;
import com.example.backend.user.Status;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationRequest {
    private String username;
    private String email;
    private String password;
    private Role role;
    private String firstName;
    private String lastName;
    private String height;
    private String weight;
    private Gender gender;
    private Status status;
}
