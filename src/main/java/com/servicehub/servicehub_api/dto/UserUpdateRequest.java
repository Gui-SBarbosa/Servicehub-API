package com.servicehub.servicehub_api.dto;
import jakarta.validation.constraints.*;
public record UserUpdateRequest(
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @Size(max = 20) String phone,
        @Size(max = 2000) String bio,
        @Size(max = 500) String avatarUrl) { }
