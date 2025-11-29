package com.app.EcommerceSOA.controller;

import com.app.EcommerceSOA.model.User;
import com.app.EcommerceSOA.security.GoogleVerifier;
import com.app.EcommerceSOA.security.JwtService;
import com.app.EcommerceSOA.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final GoogleVerifier googleVerifier;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        userService.register(user);
        return ResponseEntity.ok("✅ Registration successful! Please check your email to verify your account.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        // 🔹 Check if user exists
        User existingUser = userService.findByEmail(user.getEmail())
                .orElseThrow(() -> new RuntimeException("❌ User not found."));

        // 🔹 Block unverified accounts
        if (!existingUser.isVerified()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "⚠️ Please verify your email before logging in."));
        }

        // 🔹 Authenticate credentials
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));

        // 🔹 Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        // 🔹 Return both token and user info
        return ResponseEntity.ok(Map.of(
                "message", "✅ Login successful",
                "token", token,
                "user", Map.of(
                        "firstName", existingUser.getFirstName(),
                        "lastName", existingUser.getLastName(),
                        "email", existingUser.getEmail(),
                        "role", existingUser.getRole())));
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody Map<String, String> body) throws Exception {

        String token = body.get("token");

        var payload = googleVerifier.verify(token);
        if (payload == null) {
            return ResponseEntity.status(401).body("Invalid Google Token");
        }

        String email = payload.getEmail();
        String name = (String) payload.get("name");

        User user = userService.findOrCreateGoogleUser(email, name);

        String jwt = jwtService.generateToken(user.getEmail());

        // 🔹 Return both token and user info (same format as regular login)
        return ResponseEntity.ok(Map.of(
                "message", "✅ Google login successful",
                "token", jwt,
                "user", Map.of(
                        "firstName", user.getFirstName() != null ? user.getFirstName() : "",
                        "lastName", user.getLastName() != null ? user.getLastName() : "",
                        "email", user.getEmail(),
                        "role", user.getRole())));
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam("token") String token) {
        String result = userService.verifyUser(token);
        return ResponseEntity.ok(result);
    }
}