package com.yarukov.service;

import com.yarukov.dao.UserDAO;
import com.yarukov.dto.UserDTO;
import com.yarukov.model.Role;
import com.yarukov.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserDAO userDAO;
    private final JwtService jwtService;

    @Transactional
    public Map<String, String> register(UserDTO dto) {
        if (userDAO.findByUsername(dto.getUsername()).isPresent()) {
            throw new IllegalStateException("Пользователь с именем '" + dto.getUsername() + "' уже существует!");
        }
        Role role = dto.getRole() != null ? dto.getRole() : Role.USER;

        User user = User.builder()
                .username(dto.getUsername())
                .passwordHash(hashPassword(dto.getPassword()))
                .role(role)
                .build();
        userDAO.save(user);

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return Map.of(
                "token", token,
                "username", user.getUsername(),
                "role", user.getRole().name()
        );
    }

    public Map<String, String> login(UserDTO dto) {
        User user = userDAO.findByUsername(dto.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Неверный логин или пароль"));

        if (!user.getPasswordHash().equals(hashPassword(dto.getPassword()))) {
            throw new IllegalArgumentException("Неверный логин или пароль");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return Map.of(
                "token", token,
                "username", user.getUsername(),
                "role", user.getRole().name()
        );
    }

    private String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}