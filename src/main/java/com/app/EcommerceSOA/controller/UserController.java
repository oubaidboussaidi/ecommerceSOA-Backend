package com.app.EcommerceSOA.controller;

import com.app.EcommerceSOA.model.User;
import com.app.EcommerceSOA.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(
            @RequestBody User updatedUser,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(
                userService.updateUser(updatedUser, token));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> request,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(
                userService.changePassword(request.get("oldPassword"), request.get("newPassword"), token));
    }

    // Helper method to extract email from JWT token
    private String extractEmailFromToken(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return userService.getJwtService().extractEmail(token);
    }

    @PostMapping("/favorites/{productId}")
    public ResponseEntity<Map<String, Object>> addToFavorites(
            @PathVariable Long productId,
            @RequestHeader("Authorization") String token) {
        String email = extractEmailFromToken(token);
        return ResponseEntity.ok(userService.addFavorite(email, productId));
    }

    @DeleteMapping("/favorites/{productId}")
    public ResponseEntity<Map<String, Object>> removeFromFavorites(
            @PathVariable Long productId,
            @RequestHeader("Authorization") String token) {
        String email = extractEmailFromToken(token);
        return ResponseEntity.ok(userService.removeFavorite(email, productId));
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<String>> getFavorites(@RequestHeader("Authorization") String token) {
        String email = extractEmailFromToken(token);
        return ResponseEntity.ok(userService.getUserFavorites(email));
    }
}
