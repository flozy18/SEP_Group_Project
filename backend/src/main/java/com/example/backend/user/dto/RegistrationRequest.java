package com.example.backend.user.dto;

import com.example.backend.user.entities.enums.Gender;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.entities.enums.Status;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Date;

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
    private Date birthday;
}
