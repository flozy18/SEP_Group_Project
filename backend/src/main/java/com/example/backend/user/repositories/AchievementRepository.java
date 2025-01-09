package com.example.backend.user.repositories;

import com.example.backend.user.entities.Achievement;
import com.example.backend.user.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    boolean existsByUserProfileAndNameAndAchieved(UserProfile userProfile, String name, boolean achieved);
    List<Achievement> findByUserProfileAndAchieved(UserProfile userProfile, boolean achieved);

}