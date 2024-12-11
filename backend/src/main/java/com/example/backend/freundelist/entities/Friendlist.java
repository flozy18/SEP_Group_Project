package com.example.backend.freundelist.entities;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Setter
@Getter
public class Friendlist {
    @Id
    long id;
    private boolean isPublic;
    @OneToOne()
    private UserAccount user;
}

