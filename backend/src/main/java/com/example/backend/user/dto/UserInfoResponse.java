package com.example.backend.user.dto;

import com.example.backend.user.entities.enums.Gender;
import com.example.backend.user.entities.enums.Role;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {
    private String username;
    private String email;
    private Role role;
    private String firstName;
    private String lastName;
    private int height;
    private double weight;
    private Gender gender;
    private Date birthday;
    private String profilePicture; //wird zu Base64-String

}
