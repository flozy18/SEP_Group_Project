package com.example.backend.user.dto;

import com.example.backend.user.entities.enums.Gender;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.entities.enums.Status;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Date;

@Data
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
  //  private MultipartFile profilePicture;
}
