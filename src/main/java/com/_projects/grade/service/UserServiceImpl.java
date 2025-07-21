package com._projects.grade.service;

import com._projects.grade.dto.auth.RegisterRequest;
import com._projects.grade.dto.auth.UpdateUserRequestData;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.service.core.EmailService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // Needed for encoding password on create/update
    private final EmailService emailService;

    @Override
    @Transactional
    public User createUser(RegisterRequest user) {
        // --- Validation ---
        Objects.requireNonNull(user, "User request cannot be null");
        if (!StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("Password cannot be empty for a new user");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }
        if (StringUtils.hasText(user.getUsername())) {
            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                // Message d'erreur générique
                throw new IllegalArgumentException("Ce nom d'utilisateur est déjà utilisé.");
            }
        }

        // --- User Creation ---
        User newUser = new User();
        newUser.setUsername(user.getUsername());
        newUser.setEmail(user.getEmail());
        newUser.setFirstName(user.getFirstName());
        newUser.setLastName(user.getLastName());
        newUser.setRegistrationNumber(user.getRegistrationNumber());
        newUser.setRole(user.getRole());

        // Store raw password for email, then encode for persistence
        String rawPassword = user.getPassword();
        newUser.setPassword(passwordEncoder.encode(rawPassword));

        User savedUser = userRepository.save(newUser);

        // --- Email Notification ---
        if (savedUser.getEmail() != null) {
            String subject = "Bienvenue ! Vos identifiants de connexion";
            String body = "Bonjour " + savedUser.getFirstName() + ",\n\n" +
                          "Votre compte sur la plateforme de gestion des notes a été créé avec succès.\n\n" +
                          "Voici vos identifiants pour vous connecter :\n" +
                          "Email : " + savedUser.getEmail() + "\n" +
                          "Mot de passe : " + rawPassword + "\n\n" +
                          "Nous vous conseillons de changer votre mot de passe après votre première connexion.\n\n" +
                          "Cordialement,\n" +
                          "L'administration";
            try {
                emailService.sendEmail(savedUser.getEmail(), subject, body);
            } catch (Exception e) {
                // Utilisation d'un logger professionnel
                log.error("Could not send welcome email to {}: {}", savedUser.getEmail(), e.getMessage());
            }
        }

        return savedUser;
    }

    @Override
    @Transactional
    public User updateUser(Long userId, UpdateUserRequestData userUpdates) {
        Objects.requireNonNull(userId, "User ID cannot be null for update");
        Objects.requireNonNull(userUpdates, "User updates cannot be null");

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + userId)); // Throws exception if not found

        // Update mutable fields (prevent changing email/username for now, handle password separately)
        existingUser.setFirstName(userUpdates.getFirstName());
        existingUser.setLastName(userUpdates.getLastName());
        existingUser.setRegistrationNumber(userUpdates.getRegistrationNumber());
        existingUser.setRole(userUpdates.getRole());
        existingUser.setUsername(userUpdates.getUsername());
        existingUser.setEmail(userUpdates.getEmail());

        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with ID: " + userId);
        }
        // Consider adding checks (e.g., cannot delete the last admin)
        userRepository.deleteById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(Role role) {
        Objects.requireNonNull(role, "Role cannot be null for filtering");
        return userRepository.findByRole(role);
    }
}