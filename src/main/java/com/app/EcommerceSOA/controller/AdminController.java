package com.app.EcommerceSOA.controller;

import com.app.EcommerceSOA.model.User;
import com.app.EcommerceSOA.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable String email,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(userService.deleteUserByAdmin(email, token));
    }

}
