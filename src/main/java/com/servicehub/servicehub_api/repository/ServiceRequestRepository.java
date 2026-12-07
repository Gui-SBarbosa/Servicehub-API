package com.servicehub.servicehub_api.repository;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.ServiceRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    Page<ServiceRequest> findByClientId(Long clientId, Pageable pageable);
    Page<ServiceRequest> findByServiceProviderId(Long providerId, Pageable pageable);
    boolean existsByClientIdAndStatusIn(Long clientId, Collection<ServiceRequestStatus> statuses);
    boolean existsByServiceProviderIdAndStatusIn(Long providerId, Collection<ServiceRequestStatus> statuses);
}
