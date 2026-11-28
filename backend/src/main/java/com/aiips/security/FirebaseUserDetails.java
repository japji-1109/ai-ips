package com.aiips.security;

import com.google.firebase.auth.FirebaseToken;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * {@link UserDetails} implementation backed by a verified Firebase ID token.
 */
@Getter
public class FirebaseUserDetails implements UserDetails {

    public static final String DEFAULT_ROLE = "CANDIDATE";

    private final String uid;
    private final String email;
    private final String name;
    private final String role;
    private final Map<String, Object> claims;

    public FirebaseUserDetails(FirebaseToken token) {
        this.uid = token.getUid();
        this.email = token.getEmail();
        this.name = token.getName();
        Map<String, Object> tokenClaims = token.getClaims();
        this.claims = tokenClaims != null
                ? Collections.unmodifiableMap(tokenClaims)
                : Collections.emptyMap();
        Object roleClaim = this.claims.get("role");
        this.role = (roleClaim instanceof String s && !s.isBlank())
                ? s.trim().toUpperCase()
                : DEFAULT_ROLE;
    }

    public FirebaseUserDetails(String uid, String email, String name, String role) {
        this(uid, email, name, role, Collections.emptyMap());
    }

    public FirebaseUserDetails(
            String uid,
            String email,
            String name,
            String role,
            Map<String, Object> claims
    ) {
        this.uid = uid;
        this.email = email;
        this.name = name;
        this.role = (role != null && !role.isBlank()) ? role.trim().toUpperCase() : DEFAULT_ROLE;
        this.claims = claims != null ? Collections.unmodifiableMap(claims) : Collections.emptyMap();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return uid;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
