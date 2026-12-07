package com.servicehub.servicehub_api.dto;
import com.servicehub.servicehub_api.model.Role;
import jakarta.validation.constraints.NotNull;
public record RoleUpdateRequest(@NotNull Role role) { }
