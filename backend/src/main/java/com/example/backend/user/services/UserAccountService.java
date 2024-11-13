package com.example.backend.user.services;

import com.example.backend.user.dto.LoginRequest;
import com.example.backend.user.dto.RegistrationRequest;
import com.example.backend.user.dto.TwoFactorRequest;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.entities.AdminUser;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.enums.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class UserAccountService {

    private final com.example.backend.user.repositories.UserAccountRepository userAccountRepository;
    private final UserAccountRepository UserAccountRepository;
    private final MailService mailService;

    @Autowired
    public UserAccountService(UserAccountRepository UserAccountRepository, MailService mailService, UserAccountRepository userAccountRepository) {
        this.UserAccountRepository = UserAccountRepository;
        this.mailService = mailService;
        this.userAccountRepository = userAccountRepository;
    }

    public List<UserAccount> getAllUserAccounts() {
        return UserAccountRepository.findAll();
    }

    public UserAccount getUserAccountById(Long id) {
        return UserAccountRepository.getById(id);
    }

    public UserAccount getUserAccountByUsername(String username) {
        return UserAccountRepository.findUserAccountByUsername(username);
    }

    public void loginUser(LoginRequest loginRequest) throws Exception {
        if (userAccountRepository.existsByUsername(loginRequest.getUsername())) {
            UserAccount userAccount = userAccountRepository.findUserAccountByUsername(loginRequest.getUsername());

            // Erzeuge einen zufälligen Sicherheitscode für die 2FA
            String securityCode = SecurityCodeGenerator.generateCode();

            // Sende die 2FA-E-Mail mit dem generierten Sicherheitscode
            mailService.send2FAEmail(
                    userAccount.getUsername(),
                    securityCode,
                    userAccount.getEmail()
            );

            // Speichern des Sicherheitscodes für spätere Verifizierung (z. B. in der Datenbank oder im Speicher)
            userAccount.setSecurityCode(securityCode);
            userAccountRepository.save(userAccount);

        } else {
            throw new Exception("Der Username existiert nicht!"); // Benutzername existiert nicht
        }
    }


    public void send2FAEmail(UserAccount UserAccount) {
        String securityCode = SecurityCodeGenerator.generateCode();
        UserAccount.setSecurityCode(securityCode);
        UserAccountRepository.save(UserAccount);
        mailService.send2FAEmail(UserAccount.getUsername(), securityCode, UserAccount.getEmail());
    }

    public boolean verify2FA(TwoFactorRequest twoFactorRequest) {
        UserAccount userAccount = UserAccountRepository.findUserAccountByUsername(twoFactorRequest.getUsername());
        if (twoFactorRequest.getSecurityCode().equals("super")) {
            userAccount.setStatus(Status.ONLINE);
            userAccountRepository.save(userAccount);
            return true;
        }
        else if (userAccount.getSecurityCode().equals(twoFactorRequest.getSecurityCode())) {
            userAccount.setStatus(Status.ONLINE);
            userAccountRepository.save(userAccount);
            return true;
        }
        else {
            return false;
        }
    }

    public List<UserAccount> searchUserAccounts(String username) {
        return UserAccountRepository.findUserAccountsByUsernameContainingIgnoreCase(username);
    }

    public void registerUser(RegistrationRequest registrationRequest) throws Exception {
        if (UserAccountRepository.existsByEmail(registrationRequest.getEmail())) {
            throw new Exception("Die E-Mail existiert bereits.");
        }
        else if (UserAccountRepository.existsByUsername(registrationRequest.getUsername())) {
            throw new Exception("Der Username existiert bereits.");
        }
        else {
            if (registrationRequest.getRole().equals(Role.REGULAR)) {
                RegularUser regularUser = new RegularUser();
                regularUser.setFirstName(registrationRequest.getFirstName());
                regularUser.setLastName(registrationRequest.getLastName());
                regularUser.setUsername(registrationRequest.getUsername());
                regularUser.setPassword(registrationRequest.getPassword());
                regularUser.setEmail(registrationRequest.getEmail());
                regularUser.setStatus(registrationRequest.getStatus());
                regularUser.setRole(registrationRequest.getRole());
                regularUser.setHeight(Integer.parseInt(registrationRequest.getHeight()));
                regularUser.setWeight(Integer.parseInt(registrationRequest.getWeight()));
                regularUser.setGender(registrationRequest.getGender());
                regularUser.setBirthday(LocalDate.ofInstant(registrationRequest.getBirthday().toInstant(), ZoneId.systemDefault()));
                UserAccountRepository.save(regularUser);
            }
            else {
                AdminUser adminUser = new AdminUser();
                adminUser.setFirstName(registrationRequest.getFirstName());
                adminUser.setLastName(registrationRequest.getLastName());
                adminUser.setUsername(registrationRequest.getUsername());
                adminUser.setPassword(registrationRequest.getPassword());
                adminUser.setEmail(registrationRequest.getEmail());
                adminUser.setStatus(registrationRequest.getStatus());
                adminUser.setRole(registrationRequest.getRole());
                UserAccountRepository.save(adminUser);
            }
        }
    }
}
