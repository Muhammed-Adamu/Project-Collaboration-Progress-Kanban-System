package com.kanban.config;

import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds three sample accounts on first startup so the system can be
 * demonstrated immediately. Passwords are hashed at runtime rather than
 * stored as static hashes in SQL.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seed("leader", "Leader123", "Team Leader", "leader@example.com");
        seed("member", "Member123", "Team Member", "member@example.com");
        seed("advisor", "Advisor123", "Faculty Advisor", "advisor@example.com");
    }

    private void seed(String username, String password, String realName, String email) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setEmail(email);
        userRepository.save(user);
    }
}
