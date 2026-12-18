package com.example.orderapp.service;

import com.example.orderapp.dto.RegisterRequest;
import com.example.orderapp.dto.UserResponse;
import com.example.orderapp.entity.Role;
import com.example.orderapp.entity.RoleName;
import com.example.orderapp.entity.User;
import com.example.orderapp.exception.DuplicateResourceException;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.RoleRepository;
import com.example.orderapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Public self-registration always creates a USER. Admins are promoted by a SUPER_ADMIN. */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
        Role role = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role USER not found"));
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        return DtoMapper.toUserResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return DtoMapper.toUserResponse(user);
    }
}
