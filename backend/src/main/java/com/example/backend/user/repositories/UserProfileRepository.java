package com.example.backend.user.repositories;

import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    UserProfile getUserProfileById(Long id);
    //Filtert UserAccount-Objekte nach username, ignoriert Groß-/Kleinschreibung und verwendet LIKE, um nur teilweise Übereinstimmungen zu finden
    @Query("SELECT UserProfile p FROM UserAccount a JOIN a.userProfile WHERE LOWER(a.username) LIKE LOWER(CONCAT('%', :username, '%'))")
    List<UserProfile> findUserProfilesByUsernameContainingIgnoreCase(@Param("username") String username);
}
