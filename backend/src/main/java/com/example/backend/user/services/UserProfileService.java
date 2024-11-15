package com.example.backend.user.services;

import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.repositories.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    @Autowired
    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

   public UserProfile getUserProfileById(Long id) {
        return userProfileRepository.getUserProfileById(id);
    }

    public List<UserProfile> findUserProfilesByUsername(String username) {
        return userProfileRepository.findUserProfilesByUsernameContainingIgnoreCase(username);
    }

    public UserProfile save(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }


}
