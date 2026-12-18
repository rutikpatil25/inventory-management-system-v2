package com.example.orderapp.service;

import com.example.orderapp.dto.UserResponse;
import com.example.orderapp.entity.Role;
import com.example.orderapp.entity.RoleName;
import com.example.orderapp.entity.User;
import com.example.orderapp.exception.BadRequestException;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.RoleRepository;
import com.example.orderapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** User / role management (SUPER_ADMIN only - enforced in SecurityConfig). */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(DtoMapper::toUserResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return DtoMapper.toUserResponse(findUser(id));
    }

    @Transactional
    public UserResponse changeRole(Long id, RoleName roleName, String actingEmail) {
        User user = findUser(id);
        if (user.getEmail().equalsIgnoreCase(actingEmail)) {
            throw new BadRequestException("You cannot change your own role");
        }
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
        user.setRole(role);
        return DtoMapper.toUserResponse(user);
    }

    @Transactional
    public UserResponse setEnabled(Long id, boolean enabled, String actingEmail) {
        User user = findUser(id);
        if (user.getEmail().equalsIgnoreCase(actingEmail)) {
            throw new BadRequestException("You cannot enable/disable your own account");
        }
        user.setEnabled(enabled);
        return DtoMapper.toUserResponse(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
