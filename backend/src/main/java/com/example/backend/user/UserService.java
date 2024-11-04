package sepmove.user;

import org.apache.catalina.User;
import org.springframework.stereotype.Service;
import sepmove.activity.ActivitySummary;
import sepmove.activity.ActivityTrack;
import sepmove.dto.LoginRequest;
import sepmove.dto.RegistrationRequest;
import sepmove.dto.TwoFactorRequest;
import sepmove.dto.UserProfileUpdateRequest;

import java.util.List;

@Service
public class UserService {
    public void save(User user) {
    }

    public List<User> findAll() {
        return null;
    }

    public List<ActivityTrack> getActivities(Long userId) {
        return null;
    }

    public ActivitySummary getActivitySummary(Long userId) {
    return null;
    }

    public UserProfile updateProfile(Long userId, UserProfile userProfile) {
        return null;
    }

    public User getUserProfile(Long userId) {
        return null;
    }

    public User registerUser(RegistrationRequest registrationRequest) {
        return null;
    }

    public String loginUser(LoginRequest loginRequest) {
        return null;
    }

    public boolean verifyTwoFactorAuth(TwoFactorRequest twoFactorRequest) {
        return false;
    }

    public User updateUserProfile(Long userId, UserProfileUpdateRequest updateRequest) {
        return null;
    }

    public void deleteUserProfile(Long userId) {
    }
}
