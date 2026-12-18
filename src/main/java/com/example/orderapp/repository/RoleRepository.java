package com.example.orderapp.repository;

import com.example.orderapp.entity.Role;
import com.example.orderapp.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
