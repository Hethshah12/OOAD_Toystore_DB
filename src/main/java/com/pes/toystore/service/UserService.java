package com.pes.toystore.service;

import com.pes.toystore.dto.RegisterDto;
import com.pes.toystore.model.Role;
import com.pes.toystore.model.User;
import com.pes.toystore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service layer encapsulates all business logic for User operations.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection (Dependency Inversion Principle)
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new CUSTOMER account.
     * Generates an email verification token stored in DB.
     *
     * @param dto validated form data
     * @return the saved User entity
     * @throws IllegalArgumentException if email already exists or passwords mismatch
     */
    @Transactional
    public User registerUser(RegisterDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.CUSTOMER);
        user.setEmailVerified(false);
        user.setVerificationToken(UUID.randomUUID().toString());

        return userRepository.save(user);
    }

    /**
     * Verifies the user's email using the token sent during registration.
     * In a real app, a verification email would be sent via JavaMailSender.
     * For this project, the token can be auto-verified via a direct link.
     *
     * @param token UUID token
     * @return true if verified successfully
     */
    @Transactional
    public boolean verifyEmail(String token) {
        Optional<User> optUser = userRepository.findByVerificationToken(token);
        if (optUser.isEmpty()) return false;

        User user = optUser.get();
        user.setEmailVerified(true);
        user.setVerificationToken(null); // invalidate the token after use
        userRepository.save(user);
        return true;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}
