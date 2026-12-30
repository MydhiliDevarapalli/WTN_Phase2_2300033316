package com.nexora.auth.entity;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class AuthUser implements UserDetails {
    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 30)
    private String role;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AuthUser() { }

    public static AuthUser customer(String name, String email, String phone, String passwordHash) {
        AuthUser user = new AuthUser();
        user.id = UUID.randomUUID().toString();
        user.name = name.trim();
        user.email = email.trim().toLowerCase();
        user.phone = phone == null || phone.isBlank() ? null : phone.trim();
        user.passwordHash = passwordHash;
        user.role = "ROLE_CUSTOMER";
        user.enabled = true;
        user.createdAt = Instant.now();
        return user;
    }

    public static AuthUser administrator(String email, String passwordHash) {
        AuthUser user = new AuthUser();
        user.id = UUID.randomUUID().toString();
        user.name = "NEXORA Administrator";
        user.email = email.trim().toLowerCase();
        user.passwordHash = passwordHash;
        user.role = "ROLE_ADMIN";
        user.enabled = true;
        user.createdAt = Instant.now();
        return user;
    }

    @PrePersist
    void beforeInsert() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return email; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority(role)); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
