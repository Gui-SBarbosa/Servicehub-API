package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.exception.BusinessRuleException;
import com.servicehub.servicehub_api.exception.ForbiddenException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.*;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.util.InputSanitizer;
import com.servicehub.servicehub_api.util.SortSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
@Transactional
public class ServiceOfferingService {
    private static final Set<String> ALLOWED_SORT = Set.of("id", "title", "price", "category", "createdAt");
    private final ServiceOfferingRepository services;
    private final CurrentUserService current;

    public ServiceOfferingService(ServiceOfferingRepository services, CurrentUserService current) {
        this.services = services;
        this.current = current;
    }

    @Transactional(readOnly = true)
    public Page<ServiceOfferingResponse> findPublic(Pageable pageable) {
        return services.findByActiveTrue(SortSanitizer.restrict(pageable, ALLOWED_SORT))
                .map(ServiceOfferingResponse::from);
    }

    @Transactional(readOnly = true)
    public ServiceOfferingResponse findById(Long id) {
        return ServiceOfferingResponse.from(get(id));
    }

    public ServiceOfferingResponse create(ServiceOfferingRequest request) {
        UserAccount user = current.get();
        if (user.getRole() != Role.PROVIDER)
            throw new ForbiddenException("Somente prestadores podem publicar serviços");
        return ServiceOfferingResponse.from(services.save(new ServiceOffering(required(request.title(), "Título"),
                InputSanitizer.text(request.description()), request.price(), request.category(), user)));
    }

    @Transactional(readOnly = true)
    public Page<ServiceOfferingResponse> mine(Pageable pageable) {
        UserAccount user = current.get();
        if (user.getRole() != Role.PROVIDER)
            throw new ForbiddenException("Somente prestadores possuem serviços publicados");
        return services.findByProviderId(user.getId(), SortSanitizer.restrict(pageable, ALLOWED_SORT))
                .map(ServiceOfferingResponse::from);
    }

    public ServiceOfferingResponse update(Long id, ServiceOfferingRequest request) {
        ServiceOffering service = get(id);
        authorizeProviderOrAdmin(service);
        service.update(required(request.title(), "Título"), InputSanitizer.text(request.description()), request.price(),
                request.category());
        return ServiceOfferingResponse.from(service);
    }

    public void deactivate(Long id) {
        ServiceOffering service = get(id);
        authorizeProviderOrAdmin(service);
        service.deactivate();
    }

    private ServiceOffering get(Long id) {
        return services.findById(id).orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado: " + id));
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
