package com.servicehub.servicehub_api.dto;
import jakarta.validation.constraints.*;
public record ReviewRequest(@NotNull @Min(1) @Max(5) Short rating, @Size(max = 1000) String comment) { }
