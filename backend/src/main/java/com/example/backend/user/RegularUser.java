package com.example.backend.user;
import jakarta.persistence.*;

import java.time.LocalDate;
enum Gender {
    MALE, FEMALE,DIVERSE
}
@Entity
public class RegularUser {

    @Id
    private Long id;
    private LocalDate brithday;
    private int height;
    private double weight;
    @Enumerated(EnumType.STRING)
    private Gender gender;



    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="user_id")
    private User user;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
    public void setBrithday(LocalDate brithday) {
        this.brithday = brithday;
    }
    public LocalDate getBrithday() {
        return brithday;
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

    public void setUser(User user) {
        this.user = user;
    }
    public User getUser() {
        return user;
    }
    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }
}