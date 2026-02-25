package com.admission.crm.service;  // ✅ Service package

import com.admission.crm.entity.User;  // ✅ Entity package
import com.admission.crm.repository.UserRepository;  // ✅ Repository package
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;  // ✅ Constructor injection

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        if (!user.isEnabled()) {
            throw new DisabledException("User account is disabled: " + username);
        }

        // ✅ Spring Security expects role format: "ROLE_ADMIN", "ROLE_OFFICER", etc.
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))  // e.g., "ROLE_ADMIN"
        );
    }
}