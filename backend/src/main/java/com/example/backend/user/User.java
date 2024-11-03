package com.example.backend.user;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

enum Role{
    ADMIN,REGULAR
}
@Entity
public class User {


    @Id
    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String securitycode;
    @Enumerated(EnumType.STRING) //so kann Role in DB gespeichert werden
    private Role role;


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
    public void setUsername(String username) {
        this.username = username;

    }
    public String getUsername() {
        return username;

    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;

    }
    public String getFirstName() {
        return firstName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;

    }
    public String getLastName() {
        return lastName;

    }
    public void setEmail(String email) {
        this.email = email;

    }
    public String getEmail() {
        return email;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getPassword() {
        return password;
    }
    public void setSecuritycode(String securitycode) {
        this.securitycode = securitycode;
    }
    public String getSecuritycode() {
        return securitycode;
    }
    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }


}