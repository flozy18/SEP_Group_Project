package com.example.backend.user.repositories;

import com.example.backend.user.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    //Filtert UserAccount-Objekte nach username, ignoriert Groß-/Kleinschreibung und verwendet LIKE, um nur teilweise Übereinstimmungen zu finden
    // @Query("SELECT UserProfile p FROM UserAccount a JOIN a.userProfile WHERE LOWER(a.username) LIKE LOWER(CONCAT('%', :username, '%'))")
    List<UserProfile> findUserProfilesByUsernameContainingIgnoreCase(String username);

    @Query("SELECT u FROM UserProfile u " +
            "JOIN u.activities a " +
            "JOIN u.activitySummary s")
    List<UserProfile> findAllWithActivitiesAndActivitySummary();

    @Query("SELECT u FROM UserProfile u WHERE u.userAccount.id=:userId")
    UserProfile findByUserId(@Param("userId") Long userId);
}
