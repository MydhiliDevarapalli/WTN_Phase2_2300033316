package com.nexora.auth.config;

import com.nexora.auth.entity.AuthUser;
import com.nexora.auth.repository.AuthUserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final AuthUserRepository users;
    private final PasswordEncoder passwords;
    private final String email;
    private final String password;

    public AdminBootstrap(AuthUserRepository users, PasswordEncoder passwords,
                          @Value("${security.admin.email:}") String email,
                          @Value("${security.admin.password:}") String password) {
        this.users = users; this.passwords = passwords; this.email = email; this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) return;
        if (email.isBlank() || password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72 || !email.contains("@")) {
            throw new IllegalStateException("Set a valid ADMIN_EMAIL and an ADMIN_PASSWORD of 12 to 72 UTF-8 bytes");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        var existing = users.findByEmailIgnoreCase(normalizedEmail);
        if (existing.isPresent()) {
            if (!"ROLE_ADMIN".equals(existing.get().getRole()))
                throw new IllegalStateException("Configured administrator email is already used by a customer account");
            return;
        }
        try {
            users.saveAndFlush(AuthUser.administrator(normalizedEmail, passwords.encode(password)));
        } catch (DataIntegrityViolationException exception) {
            if (users.findByEmailIgnoreCase(normalizedEmail).filter(user -> "ROLE_ADMIN".equals(user.getRole())).isEmpty()) throw exception;
        }
    }
}
