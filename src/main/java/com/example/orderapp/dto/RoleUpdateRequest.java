package com.example.orderapp.dto;

import com.example.orderapp.entity.RoleName;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull(message = "Role is required (USER, ADMIN or SUPER_ADMIN)") RoleName role) {}
