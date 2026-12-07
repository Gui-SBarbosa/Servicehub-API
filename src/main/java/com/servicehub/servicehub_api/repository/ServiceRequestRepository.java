package com.servicehub.servicehub_api.repository;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.ServiceRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Collection;
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long>, JpaSpecificationExecutor<ServiceRequest> {
    boolean existsByClientIdAndStatusIn(Long clientId, Collection<ServiceRequestStatus> statuses);
    boolean existsByServiceProviderIdAndStatusIn(Long providerId, Collection<ServiceRequestStatus> statuses);
    boolean existsByServiceIdAndStatusIn(Long serviceId, Collection<ServiceRequestStatus> statuses);
}
