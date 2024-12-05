package com.example.backend.user.entities;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.user.entities.enums.Gender;
import com.example.backend.user.entities.enums.Role;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Getter
@Setter
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_account_id", referencedColumnName = "id", nullable = false)
    private UserAccount userAccount;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "activity_summary_id", referencedColumnName = "id")
    private ActivitySummary activitySummary; //falls der User ein admin ist, ist das einfach null

    @OneToMany(mappedBy = "userProfile", fetch = FetchType.LAZY)
    private List<Activity> activities = new ArrayList<>();

    //fuer jeden user
    private String username;
    private String email;
    private Role role;
    private String firstName;
    private String lastName;

    //nur fuer regular user
    private int height;
    private double weight;

    @Enumerated(EnumType.STRING)
    private Gender gender;
    private Date birthday;
}
