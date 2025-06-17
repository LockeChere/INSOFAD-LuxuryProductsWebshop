package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.DAO.UserRepository;
import com.luxuryproductsholding.api.models.CustomUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userDAO) {
        this.userRepository = userDAO;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        CustomUser customUser = userRepository.findByEmail(email);
        if (customUser == null) {
            throw new UsernameNotFoundException("Gebruiker niet gevonden met e-mail: " + email);
        }

        List<GrantedAuthority> authorities = new ArrayList<>();

        // Add the user's role as an authority
        if (customUser.getRole() != null && !customUser.getRole().isEmpty()) {
            // Check if the role already starts with "ROLE_"
            String role = customUser.getRole();
            if (!role.startsWith("ROLE_")) {
                role = "ROLE_" + role;
            }
            authorities.add(new SimpleGrantedAuthority(role));
        } else {
            // Default to ROLE_USER if no role is specified
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        return new User(
                customUser.getEmail(),
                customUser.getPassword(),
                authorities
        );
    }

    public CustomUser getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userRepository.findByEmail(userDetails.getUsername());
        }
        return null;
    }

    public boolean isUserAuthorized(CustomUser authenticatedUser, long id) {
        return authenticatedUser != null &&
                (authenticatedUser.getId() == id);
    }

    public Optional<CustomUser> getUserById(long id) {
        return userRepository.findById(id);
    }
}
