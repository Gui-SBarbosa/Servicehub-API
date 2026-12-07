package com.servicehub.servicehub_api.repository;
import com.servicehub.servicehub_api.model.ServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long>, JpaSpecificationExecutor<ServiceOffering> {
    @Modifying
    @Query("update ServiceOffering s set s.active = false where s.provider.id = :providerId and s.active = true")
    void deactivateAllByProviderId(Long providerId);
}
