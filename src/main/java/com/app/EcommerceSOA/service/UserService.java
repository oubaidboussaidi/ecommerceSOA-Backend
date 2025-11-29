package com.app.EcommerceSOA.service;

import com.app.EcommerceSOA.model.User;
import com.app.EcommerceSOA.model.VerificationToken;
import com.app.EcommerceSOA.repository.UserRepository;
import com.app.EcommerceSOA.repository.VerificationTokenRepository;
import com.app.EcommerceSOA.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Admin: get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Register new user (non-Google)
    public User register(User user) {
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("❌ Email already exists! Please use a different one.");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setVerified(false);
        userRepository.save(user);

        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = VerificationToken.builder()
                .token(token)
                .userEmail(user.getEmail())
                .expiryDate(LocalDateTime.now().plusHours(24))
                .build();

        tokenRepository.save(verificationToken);
        emailService.sendVerificationEmail(user.getEmail(), token);

        return user;
    }

    // Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Verify user email via token
    public String verifyUser(String token) {
        Optional<VerificationToken> optionalToken = tokenRepository.findByToken(token);
        if (optionalToken.isEmpty()) {
            return "❌ Invalid or expired verification token.";
        }

        VerificationToken verificationToken = optionalToken.get();

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(verificationToken);
            return "❌ Token expired.";
        }

        Optional<User> userOpt = userRepository.findByEmail(verificationToken.getUserEmail());
        if (userOpt.isEmpty()) {
            return "❌ User not found.";
        }

        User user = userOpt.get();
        user.setVerified(true);
        userRepository.save(user);
        tokenRepository.delete(verificationToken);

        return "✅ Email verified successfully for: " + user.getEmail();
    }

    // Find or create user on Google login
    public User findOrCreateGoogleUser(String email, String name) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User u = new User();
                    u.setEmail(email);
                    u.setFirstName(name);
                    u.setRole("USER");
                    u.setVerified(true); // Google accounts are already verified
                    return userRepository.save(u);
                });
    }

    // Update user profile info based on JWT token
    public User updateUser(User updatedUser, String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String email = jwtService.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("❌ User not found."));

        if (updatedUser.getFirstName() != null) {
            user.setFirstName(updatedUser.getFirstName());
        }
        if (updatedUser.getLastName() != null) {
            user.setLastName(updatedUser.getLastName());
        }

        userRepository.save(user);
        return user;
    }

    // Change password after verifying old password
    public Map<String, String> changePassword(String oldPassword, String newPassword, String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String email = jwtService.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("❌ User not found."));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("❌ Old password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return Map.of("message", "✅ Password updated successfully");
    }

    // Admin: delete a user by email with safety checks
    public Map<String, String> deleteUserByAdmin(String targetEmail, String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String adminEmail = jwtService.extractEmail(token);

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("❌ Admin not found."));

        if (!admin.getRole().equals("ADMIN")) {
            throw new RuntimeException("❌ Only admins can perform this action.");
        }

        User target = userRepository.findByEmail(targetEmail)
                .orElseThrow(() -> new RuntimeException("❌ Target user not found."));

        if (target.getRole().equals("ADMIN")) {
            throw new RuntimeException("❌ You cannot delete another admin.");
        }

        if (target.getEmail().equals(admin.getEmail())) {
            throw new RuntimeException("❌ You cannot delete your own admin account.");
        }

        userRepository.delete(target);

        return Map.of("message", "✅ User deleted successfully");
    }

    // Favorites feature

    public void addFavorite(String email, String itemId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> favorites = user.getFavorites();
        if (favorites == null) {
            favorites = new ArrayList<>();
        }

        if (!favorites.contains(itemId.trim())) {
            favorites.add(itemId.trim());
            user.setFavorites(favorites);
            userRepository.save(user);
        }
    }

    public boolean removeFavorite(String email, String itemId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> favorites = user.getFavorites();
        if (favorites == null)
            return false;

        String normalized = itemId.trim().replace("\"", "");

        List<String> updated = new ArrayList<>(favorites);
        boolean removed = updated.removeIf(f -> f.trim().replace("\"", "").equalsIgnoreCase(normalized));

        if (removed) {
            user.setFavorites(updated);
            userRepository.save(user);
        }

        return removed;
    }

    public List<String> getFavorites(String email) {
        return userRepository.findByEmail(email)
                .map(User::getFavorites)
                .orElse(Collections.emptyList());
    }

    public JwtService getJwtService() {
        return this.jwtService;
    }

    public Map<String, Object> addFavorite(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getFavorites() == null) {
            user.setFavorites(new ArrayList<>());
        }

        String productIdStr = String.valueOf(productId);
        if (!user.getFavorites().contains(productIdStr)) {
            user.getFavorites().add(productIdStr);
            userRepository.save(user);
        }

        return Map.of("message", "Added to favorites", "favorites", user.getFavorites());
    }

    public Map<String, Object> removeFavorite(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getFavorites() != null) {
            user.getFavorites().remove(String.valueOf(productId));
            userRepository.save(user);
        }

        return Map.of("message", "Removed from favorites", "favorites", user.getFavorites());
    }

    public List<String> getUserFavorites(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getFavorites() != null ? user.getFavorites() : new ArrayList<>();
    }

    public List<Map<String, Object>> getTopFavoritedProducts(int limit) {
        // Get all users
        List<User> allUsers = userRepository.findAll();

        // Count favorites for each product
        Map<Long, Integer> favoriteCounts = new HashMap<>();
        for (User user : allUsers) {
            if (user.getFavorites() != null) {
                for (String productIdStr : user.getFavorites()) {
                    try {
                        Long productId = Long.parseLong(productIdStr);
                        favoriteCounts.put(productId, favoriteCounts.getOrDefault(productId, 0) + 1);
                    } catch (NumberFormatException e) {
                        // Skip invalid product IDs
                    }
                }
            }
        }

        // Sort by count and get top products
        return favoriteCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("productId", entry.getKey());
                    result.put("favoriteCount", entry.getValue());
                    return result;
                })
                .collect(java.util.stream.Collectors.toList());
    }
}
