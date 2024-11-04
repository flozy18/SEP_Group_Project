package com.example.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    UserAccount findUserAccountByUsername(String username);
    List<UserAccount> findUsersByUsernameContainingIgnoreCase(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
