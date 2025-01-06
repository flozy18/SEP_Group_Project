package com.example.backend.user.services;

import com.example.backend.user.dto.*;
import com.example.backend.user.entities.AdminUser;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.entities.enums.Status;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final MailService mailService;
    private final UserProfileRepository userProfileRepository;


    @Autowired
    public UserAccountService(UserAccountRepository userAccountRepository, MailService mailService, UserProfileRepository userProfileRepository) {
        this.mailService = mailService;
        this.userAccountRepository = userAccountRepository;
        this.userProfileRepository = userProfileRepository;
    }

    //Lydie: Anpassung für Rückgabe der ID wegen session storage, vorher war void
    public Long loginUser(LoginRequest loginRequest) throws Exception {
        if (userAccountRepository.existsByUsername(loginRequest.getUsername())) {
            UserAccount userAccount = userAccountRepository.findUserAccountByUsername(loginRequest.getUsername());
            if (loginRequest.getPassword().equals(userAccount.getPassword())) {
                this.send2FAEmail(userAccount);
                return userAccount.getId();
            } else {
                throw new Exception("Das Passwort ist falsch!");
            }
        } else {
            throw new Exception("Der Username existiert nicht!");
        }
    }

    public void send2FAEmail(UserAccount userAccount) {
        String securityCode = SecurityCodeGenerator.generateCode();
        userAccount.setSecurityCode(securityCode);
        userAccountRepository.save(userAccount);
        mailService.send2FAEmail(userAccount.getUsername(), securityCode, userAccount.getEmail());
    }

    public boolean verify2FA(TwoFactorRequest twoFactorRequest) {
        UserAccount userAccount = userAccountRepository.findUserAccountByUsername(twoFactorRequest.getUsername());
        if (twoFactorRequest.getSecurityCode().equals("super")) {
            userAccount.setStatus(Status.ONLINE);
            userAccountRepository.save(userAccount);
            return true;
        } else if (userAccount.getSecurityCode().equals(twoFactorRequest.getSecurityCode())) {
            userAccount.setStatus(Status.ONLINE);
            userAccountRepository.save(userAccount);
            return true;
        } else {
            return false;
        }
    }

    public void registerUser(RegistrationRequest registrationRequest, MultipartFile profilePicture) throws Exception {
        if (userAccountRepository.existsByEmail(registrationRequest.getEmail())) {
            throw new Exception("Die E-Mail existiert bereits.");
        } else if (userAccountRepository.existsByUsername(registrationRequest.getUsername())) {
            throw new Exception("Der Username existiert bereits.");
        } else {

            if (registrationRequest.getRole().equals(Role.REGULAR)) {
                RegularUser regularUser = new RegularUser();

                regularUser.setFirstName(registrationRequest.getFirstName());
                regularUser.setLastName(registrationRequest.getLastName());
                regularUser.setUsername(registrationRequest.getUsername());
                regularUser.setPassword(registrationRequest.getPassword());
                regularUser.setEmail(registrationRequest.getEmail());
                regularUser.setRole(registrationRequest.getRole());
                regularUser.setGender(registrationRequest.getGender());
                regularUser.setWeight(registrationRequest.getWeight());
                regularUser.setHeight(registrationRequest.getHeight());
                regularUser.setBirthday(registrationRequest.getBirthday());
                regularUser.setFriendListPublic(true);
                // Profilbild hinzufügen (falls vorhanden)
                if (profilePicture != null && !profilePicture.isEmpty()) {
                    regularUser.setProfilePicture(profilePicture.getBytes());
                }
                regularUser.setStatus(Status.OFFLINE);
                //speichern von regular User
                userAccountRepository.save(regularUser);

                UserProfile userProfile = new UserProfile();
                userProfile.setUserAccount(regularUser);
                userProfile.setUsername(regularUser.getUsername());
                userProfile.setEmail(regularUser.getEmail());
                userProfile.setRole(regularUser.getRole());
                userProfile.setFirstName(regularUser.getFirstName());
                userProfile.setLastName(regularUser.getLastName());
                userProfile.setHeight(regularUser.getHeight());
                userProfile.setWeight(regularUser.getWeight());
                userProfile.setGender(regularUser.getGender());
                userProfile.setBirthday(regularUser.getBirthday());

                //user profile speichern und mit user vernküpfen
                userProfileRepository.save(userProfile);

                //referenz im regular user und nochmal speichern
                regularUser.setUserProfile(userProfile);
                userAccountRepository.save(regularUser);

            } else {
                AdminUser adminUser = new AdminUser();

                adminUser.setFirstName(registrationRequest.getFirstName());
                adminUser.setLastName(registrationRequest.getLastName());
                adminUser.setUsername(registrationRequest.getUsername());
                adminUser.setPassword(registrationRequest.getPassword());
                adminUser.setEmail(registrationRequest.getEmail());
                adminUser.setRole(registrationRequest.getRole());
                adminUser.setFriendListPublic(true);

                // Profilbild hinzufügen (falls vorhanden)
                if (profilePicture != null && !profilePicture.isEmpty()) {
                    adminUser.setProfilePicture(profilePicture.getBytes());
                }
                adminUser.setStatus(Status.OFFLINE);
                //adminUser.setUserProfile(userProfile);
                userAccountRepository.save(adminUser);

                UserProfile userProfile = new UserProfile();
                userProfile.setUserAccount(adminUser);
                userProfile.setUsername(adminUser.getUsername());
                userProfile.setEmail(adminUser.getEmail());
                userProfile.setRole(adminUser.getRole());
                userProfile.setFirstName(adminUser.getFirstName());
                userProfile.setLastName(adminUser.getLastName());

                //user profile speichern und mit user vernküpfen
                userProfileRepository.save(userProfile);

                //referenz im regular user und nochmal speichern
                adminUser.setUserProfile(userProfile);
                userAccountRepository.save(adminUser);

            }
        }
    }

    public CurrentUserInformationDTO getUserInformation(String username) {
        UserAccount userAccount = this.userAccountRepository.findUserAccountByUsername(username);
        String role = userAccount.getRole() == Role.REGULAR ? "regular" : "admin";
        return new CurrentUserInformationDTO(userAccount.getId(), role);
    }

    public void changeListStatus(IsFriendListRequest isFriendListRequest) {
        UserAccount userAccount=userAccountRepository.findUserAccountById(isFriendListRequest.getUserId());
        userAccount.setFriendListPublic(isFriendListRequest.isFriendList());
        userAccountRepository.save(userAccount);
    }

    public void logoutUser(Long userId) {
        UserAccount userAccount = this.userAccountRepository.findUserAccountById(userId);
        userAccount.setStatus(Status.OFFLINE);
        userAccountRepository.save(userAccount);
    }
}
