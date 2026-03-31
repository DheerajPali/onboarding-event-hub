package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.UserCreateRequest;
import com.ecommerce.userservice.dto.UserResponse;
import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.event.UserCreatedEvent;
import com.ecommerce.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private static final String USER_CREATED_TOPIC = "user-created";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    // Create a new user
    public UserResponse createUser(UserCreateRequest request) {
        logger.info("Creating user with email: {}", request.getEmail());

        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User with email " + request.getEmail() + " already exists");
        }

        // Create and save user
        User user = new User(request.getName(), request.getEmail(), request.getPhone());
        User savedUser = userRepository.save(user);

        logger.info("User created successfully with ID: {}", savedUser.getId());

        // Publish user created event to Kafka
        publishUserCreatedEvent(savedUser);

        return new UserResponse(savedUser);
    }

    // Get user by ID
    public UserResponse getUserById(Long id) {
        logger.info("Fetching user with ID: {}", id);

        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found with ID: " + id);
        }

        return new UserResponse(user.get());
    }

    // Get user by email
    public UserResponse getUserByEmail(String email) {
        logger.info("Fetching user with email: {}", email);

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found with email: " + email);
        }

        return new UserResponse(user.get());
    }

    // Get all users
    public List<UserResponse> getAllUsers() {
        logger.info("Fetching all users");

        List<User> users = userRepository.findAll();
        return users.stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }

    // Update user
    public UserResponse updateUser(Long id, UserCreateRequest request) {
        logger.info("Updating user with ID: {}", id);

        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isEmpty()) {
            throw new RuntimeException("User not found with ID: " + id);
        }

        // Check if new email is already taken by another user
        if (!existingUser.get().getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email " + request.getEmail() + " is already taken");
        }

        User user = existingUser.get();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully with ID: {}", updatedUser.getId());

        return new UserResponse(updatedUser);
    }

    // Delete user
    public void deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);

        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with ID: " + id);
        }

        userRepository.deleteById(id);
        logger.info("User deleted successfully with ID: {}", id);
    }

    // Publish user created event to Kafka
    private void publishUserCreatedEvent(User user) {
        try {
            UserCreatedEvent event = new UserCreatedEvent(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getCreatedAt()
            );

            kafkaTemplate.send(USER_CREATED_TOPIC, event);
            logger.info("Published user created event for user ID: {}", user.getId());

        } catch (Exception e) {
            logger.error("Failed to publish user created event for user ID: {}", user.getId(), e);
            // Don't throw exception here to avoid transaction rollback
        }
    }
}