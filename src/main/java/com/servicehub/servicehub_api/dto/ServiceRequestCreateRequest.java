package com.servicehub.servicehub_api.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public record ServiceRequestCreateRequest(@NotNull @Positive Long serviceId, @Future LocalDateTime scheduledAt, @Size(max = 1000) String notes) { }
