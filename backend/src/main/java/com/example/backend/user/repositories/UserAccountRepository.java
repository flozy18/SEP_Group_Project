package com.example.backend.user.repositories;

import com.example.backend.user.entities.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    UserAccount findUserAccountById(Long id);

    UserAccount findUserAccountByUsername(String username);

    List<UserAccount> findUserAccountsByUsernameContainingIgnoreCase(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
