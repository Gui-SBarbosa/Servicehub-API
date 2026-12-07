package com.servicehub.servicehub_api.dto;
import jakarta.validation.constraints.NotNull;
public record ActiveUpdateRequest(@NotNull Boolean active) { }
