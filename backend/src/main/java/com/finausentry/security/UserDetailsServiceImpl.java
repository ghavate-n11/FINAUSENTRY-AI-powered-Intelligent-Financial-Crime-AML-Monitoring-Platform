package com.finausentry.security;

import com.finausentry.model.User;
import com.finausentry.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * ============================================================================
 * FINAUSENTRY AML PLATFORM - CUSTOM USER DETAILS SERVICE
 * ============================================================================
 * Bridges the Spring Security core authentication engine with our database User
 * entity. Translates our application-level 'Role' enum (e.g. ROLE_ADMIN,
 * ROLE_FINANCIAL_ANALYST, ROLE_COMPLIANCE_OFFICER) into Spring Security's
 * GrantedAuthority collection.
 * ============================================================================
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        if (!user.isActive()) {
            throw new UsernameNotFoundException("User account is inactive. Please contact an Administrator.");
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }
}
