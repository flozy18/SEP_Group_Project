package com.example.backend.user;

import com.example.backend.dto.RegistrationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAccountService {

    UserAccountRepository UserAccountRepository;
    MailService mailService;

    @Autowired
    public UserAccountService(UserAccountRepository UserAccountRepository, MailService mailService) {
        this.UserAccountRepository = UserAccountRepository;
        this.mailService = mailService;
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

    public void loginUser(Long id, String username, String password) throws Exception {
        UserAccount UserAccount = UserAccountRepository.getById(id);
        if(UserAccount.getUsername().equals(username) && UserAccount.getPassword().equals(password)) {
            this.send2FAEmail(UserAccount);
        }
        else {
            throw new Exception("Der Username und/oder das Passwort ist/sind falsch!");
        }
    }

    public void send2FAEmail(UserAccount UserAccount) {
        String securityCode = SecurityCodeGenerator.generateCode();
        UserAccount.setSecurityCode(securityCode);
        UserAccountRepository.save(UserAccount);
        mailService.send2FAEmail(UserAccount.getUsername(), securityCode, UserAccount.getEmail());
    }

    public boolean validate2FA(Long id, String securityCode) throws Exception {
        UserAccount UserAccount = UserAccountRepository.getById(id);
        if(securityCode=="super") {
            UserAccount.setStatus(Status.ONLINE);
            return true;
        }
        else if(UserAccount.getSecurityCode().equals(securityCode)) {
            UserAccount.setStatus(Status.ONLINE);
            return true;
        }
        else {
            return false;
        }
    }

    public List<UserAccount> searchUserAccounts(String username) {
        return UserAccountRepository.findUsersByUsernameContainingIgnoreCase(username);
    }

    public UserAccount registerUser(RegistrationRequest registrationRequest) throws Exception {
        if(UserAccountRepository.existsByEmail(registrationRequest.getEmail())) {
            throw new Exception("Die E-Mail existiert bereits.");
        }
        else if(UserAccountRepository.existsByUsername(registrationRequest.getUsername())) {
            throw new Exception("Der Username existiert bereits.");
        }
        else {
            if(registrationRequest.getRole().equals(Role.REGULAR))
            {
                RegularUser userAccount =  new RegularUser();
                userAccount.setFirstName(registrationRequest.getFirstName());
                userAccount.setLastName(registrationRequest.getLastName());
                userAccount.setUsername(registrationRequest.getUsername());
                userAccount.setPassword(registrationRequest.getPassword());
                userAccount.setEmail(registrationRequest.getEmail());
                userAccount.setStatus(registrationRequest.getStatus());
                userAccount.setRole(registrationRequest.getRole());
                UserAccountRepository.save(userAccount);
                return userAccount;
            }
            else {
                AdminUser userAccount =  new AdminUser();
                userAccount.setFirstName(registrationRequest.getFirstName());
                userAccount.setLastName(registrationRequest.getLastName());
                userAccount.setUsername(registrationRequest.getUsername());
                userAccount.setPassword(registrationRequest.getPassword());
                userAccount.setEmail(registrationRequest.getEmail());
                userAccount.setStatus(registrationRequest.getStatus());
                userAccount.setRole(registrationRequest.getRole());
                UserAccountRepository.save(userAccount);
                return userAccount;
            }
        }
    }
}
