package com.example.backend.user.entities;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.user.entities.enums.Gender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;


@Entity
@Getter
@Setter
public class RegularUser extends UserAccount {

    private Date birthday;
    private int height;
    private double weight;
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @OneToMany(mappedBy = "regularUser")
    private List<Activity> activities;
}
