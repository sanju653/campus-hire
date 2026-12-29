package com.smartplacement.smartplacement.security;

import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Fetch user from our MySQL database by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        // 2. Format role as a Spring Security Authority (e.g., "ROLE_STUDENT", "ROLE_RECRUITER")
        String roleName = user.getRole() != null ? user.getRole() : "STUDENT";
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + roleName);

        // 3. Enforce account status (FR-10)
        String status = user.getAccountStatus() != null ? user.getAccountStatus() : "ACTIVE";
        boolean enabled = !"DEACTIVATED".equalsIgnoreCase(status);
        boolean accountNonLocked = !"SUSPENDED".equalsIgnoreCase(status);

        // 4. Return Spring Security's UserDetails wrapper
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                enabled,
                true,
                true,
                accountNonLocked,
                Collections.singletonList(authority)
        );
    }
}
