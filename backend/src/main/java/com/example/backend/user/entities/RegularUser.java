package com.example.backend.user.entities;
import com.example.backend.user.entities.enums.Gender;
import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
public class RegularUser extends UserAccount {

    private LocalDate birthday;
    private int height;
    private double weight;
    @Enumerated(EnumType.STRING)
    private Gender gender;



//    @OneToOne(cascade = CascadeType.ALL)
//    @JoinColumn(name="user_id")
//    private User user;

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }
    public LocalDate getBirthday() {
        return birthday;
    }
    public void setHeight(int height) {
        this.height = height;
    }
    public int getHeight() {
        return height;
    }
    public void setWeight(double weight) {
        this.weight = weight;
    }
    public double getWeight() {
        return weight;
    }

//    public void setUser(User user) {
//        this.user = user;
//    }
//    public User getUser() {
//        return user;
//    }
    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }
}