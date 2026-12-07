package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.exception.BusinessConflictException;
import com.servicehub.servicehub_api.exception.BusinessRuleException;
import com.servicehub.servicehub_api.exception.ForbiddenException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.*;
import com.servicehub.servicehub_api.repository.ReviewRepository;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.repository.ServiceRequestRepository;
import com.servicehub.servicehub_api.util.InputSanitizer;
import com.servicehub.servicehub_api.util.SortSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

@Service
@Transactional
public class ServiceOfferingService {
    private static final Set<String> ALLOWED_SORT = Set.of("id", "title", "price", "category", "createdAt");
    private static final Set<ServiceRequestStatus> ACTIVE_STATUSES = EnumSet.of(ServiceRequestStatus.PENDING, ServiceRequestStatus.ACCEPTED, ServiceRequestStatus.IN_PROGRESS);

    private final ServiceOfferingRepository services;
    private final ServiceRequestRepository requests;
    private final ReviewRepository reviews;
    private final CurrentUserService current;

    public ServiceOfferingService(ServiceOfferingRepository services, ServiceRequestRepository requests, ReviewRepository reviews, CurrentUserService current) {
        this.services = services;
        this.requests = requests;
        this.reviews = reviews;
        this.current = current;
    }

    @Transactional(readOnly = true)
    public Page<ServiceOfferingResponse> findPublic(ServiceCategory category, Long providerId, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable) {
        Specification<ServiceOffering> spec = (root, query, cb) -> cb.isTrue(root.get("active"));
        if (category != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
        if (providerId != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("provider").get("id"), providerId));
        if (minPrice != null) spec = spec.and((root, query, cb) -> cb.ge(root.get("price"), minPrice));
        if (maxPrice != null) spec = spec.and((root, query, cb) -> cb.le(root.get("price"), maxPrice));
        if (q != null && !q.isBlank()) {
            String like = "%" + q.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), like));
        }
        return services.findAll(spec, SortSanitizer.restrict(pageable, ALLOWED_SORT)).map(ServiceOfferingResponse::from);
    }

    @Transactional(readOnly = true)
    public ServiceOfferingResponse findById(Long id) {
        return ServiceOfferingResponse.from(getVisible(id));
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> reviews(Long id, Pageable pageable) {
        getVisible(id);
        return reviews.findByRequestServiceId(id, pageable).map(ReviewResponse::from);
    }

    public ServiceOfferingResponse create(ServiceOfferingRequest request) {
        UserAccount user = current.get();
        return ServiceOfferingResponse.from(services.save(new ServiceOffering(required(request.title(), "Título"),
                InputSanitizer.html(request.description()), request.price(), request.category(), user)));
    }

    public ServiceOfferingResponse update(Long id, ServiceOfferingRequest request) {
        ServiceOffering service = get(id);
        authorizeProviderOrAdmin(service);
        if (request.active() != null && !request.active() && service.isActive()) assertNoActiveOrders(service.getId());
        service.update(required(request.title(), "Título"), InputSanitizer.html(request.description()), request.price(),
                request.category());
        if (request.active() != null) service.setActive(request.active());
        return ServiceOfferingResponse.from(service);
    }

    public void deactivate(Long id) {
        ServiceOffering service = get(id);
        authorizeProviderOrAdmin(service);
        assertNoActiveOrders(service.getId());
        service.deactivate();
    }

    private void assertNoActiveOrders(Long serviceId) {
        if (requests.existsByServiceIdAndStatusIn(serviceId, ACTIVE_STATUSES)) throw new BusinessConflictException("Serviço possui solicitações ativas");
    }

    private ServiceOffering get(Long id) {
        return services.findById(id).orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado: " + id));
    }

    private ServiceOffering getVisible(Long id) {
        ServiceOffering service = get(id);
        if (!service.isActive()) {
            UserAccount user = current.getOrNull();
            boolean canSeeInactive = user != null && (user.getRole() == Role.ADMIN || service.getProvider().getId().equals(user.getId()));
            if (!canSeeInactive) throw new ResourceNotFoundException("Serviço não encontrado: " + id);
        }
        return service;
    }

    private void authorizeProviderOrAdmin(ServiceOffering service) {
        UserAccount user = current.get();
        if (user.getRole() != Role.ADMIN && !service.getProvider().getId().equals(user.getId()))
            throw new ForbiddenException("Você não pode alterar este serviço");
    }

    private String required(String value, String field) {
        String sanitized = InputSanitizer.text(value);
        if (sanitized == null)
            throw new BusinessRuleException(field + " é obrigatório");
        return sanitized;
    }
}
