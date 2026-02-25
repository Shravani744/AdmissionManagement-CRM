package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.*;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email")
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "password")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(length = 100)
    private String fullName;

    @Column(unique = true, length = 100)
    private String email;

    @Column(length = 15)
    private String phone;

    @Column(nullable = false, length = 30)
    private String role;

    @Column(nullable = false)
    private Boolean enabled = true;

    // ================= Spring Security =================

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        String formattedRole = role;

        if (formattedRole != null && !formattedRole.startsWith("ROLE_")) {
            formattedRole = "ROLE_" + formattedRole;
        }

        return Collections.singletonList(new SimpleGrantedAuthority(formattedRole));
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
        return enabled != null && enabled;
    }

    // ================= Helper Methods =================

    public boolean isAdmin() {
        return role != null && role.contains("ADMIN");
    }

    public boolean isOfficer() {
        return role != null && role.contains("OFFICER");
    }

    public boolean isManagement() {
        return role != null && role.contains("MANAGEMENT");
    }

    public String getSimpleRole() {
        if (role == null) return null;
        return role.replace("ROLE_", "");
    }

}