package com.servicehub.servicehub_api.repository;
import com.servicehub.servicehub_api.model.ServiceOffering;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {
    Page<ServiceOffering> findByActiveTrue(Pageable pageable);
    Page<ServiceOffering> findByProviderId(Long providerId, Pageable pageable);
    @Modifying
    @Query("update ServiceOffering s set s.active = false where s.provider.id = :providerId and s.active = true")
    void deactivateAllByProviderId(Long providerId);
}
