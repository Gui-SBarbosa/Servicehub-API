package com.servicehub.servicehub_api.dto;
import com.servicehub.servicehub_api.model.ServiceRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record ServiceRequestResponse(Long id, Long serviceId, String serviceTitle, Long clientId, String clientName, Long providerId, String status, BigDecimal totalPrice, LocalDateTime scheduledAt, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static ServiceRequestResponse from(ServiceRequest request) {
        return new ServiceRequestResponse(request.getId(), request.getService().getId(), request.getService().getTitle(), request.getClient().getId(), request.getClient().getFullName(), request.getService().getProvider().getId(), request.getStatus().name(), request.getTotalPrice(), request.getScheduledAt(), request.getNotes(), request.getCreatedAt(), request.getUpdatedAt());
    }
}
