package com.servicehub.servicehub_api.service;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.exception.BusinessConflictException;
import com.servicehub.servicehub_api.exception.ForbiddenException;
import com.servicehub.servicehub_api.exception.InvalidTransitionException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.*;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.repository.ServiceRequestRepository;
import com.servicehub.servicehub_api.util.InputSanitizer;
import com.servicehub.servicehub_api.util.SortSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service @Transactional
public class ServiceRequestService {
    private static final Set<String> ALLOWED_SORT = Set.of("id", "status", "scheduledAt", "totalPrice", "createdAt");
    private final ServiceRequestRepository requests; private final ServiceOfferingRepository services; private final CurrentUserService current;
    public ServiceRequestService(ServiceRequestRepository requests, ServiceOfferingRepository services, CurrentUserService current) { this.requests = requests; this.services = services; this.current = current; }

    public ServiceRequestResponse create(ServiceRequestCreateRequest dto) {
        UserAccount client = current.get();
        ServiceOffering service = services.findById(dto.serviceId()).orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado: " + dto.serviceId()));
        if (!service.isActive()) throw new BusinessConflictException("Este serviço não está disponível");
        if (service.getProvider().getId().equals(client.getId())) throw new BusinessConflictException("Você não pode contratar o próprio serviço");
        return ServiceRequestResponse.from(requests.save(new ServiceRequest(service, client, dto.scheduledAt(), InputSanitizer.html(dto.notes()))));
    }

    @Transactional(readOnly = true)
    public Page<ServiceRequestResponse> list(ServiceRequestStatus status, String role, Pageable pageable) {
        UserAccount user = current.get();
        Pageable sorted = SortSanitizer.restrict(pageable, ALLOWED_SORT);
        Specification<ServiceRequest> spec = (root, query, cb) -> cb.conjunction();
        if (user.getRole() != Role.ADMIN) {
            boolean onlyClient = "client".equalsIgnoreCase(role);
            boolean onlyProvider = "provider".equalsIgnoreCase(role);
            Specification<ServiceRequest> relation;
            if (onlyClient) relation = (root, query, cb) -> cb.equal(root.get("client").get("id"), user.getId());
            else if (onlyProvider) relation = (root, query, cb) -> cb.equal(root.get("service").get("provider").get("id"), user.getId());
            else relation = (root, query, cb) -> cb.or(cb.equal(root.get("client").get("id"), user.getId()), cb.equal(root.get("service").get("provider").get("id"), user.getId()));
            spec = spec.and(relation);
        }
        if (status != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        return requests.findAll(spec, sorted).map(ServiceRequestResponse::from);
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponse getById(Long id) {
        ServiceRequest request = get(id);
        UserAccount user = current.get();
        if (user.getRole() != Role.ADMIN && !isProvider(request, user) && !isClient(request, user)) throw new ForbiddenException("Você não participa desta solicitação");
        return ServiceRequestResponse.from(request);
    }

    public ServiceRequestResponse updateStatus(Long id, ServiceRequestStatusRequest dto) {
        ServiceRequest request = get(id);
        UserAccount user = current.get();
        boolean isProvider = isProvider(request, user);
        boolean isClient = isClient(request, user);
        if (user.getRole() != Role.ADMIN && !isProvider && !isClient) throw new ForbiddenException("Você não participa desta solicitação");
        ServiceRequestStatus from = request.getStatus();
        ServiceRequestStatus to = dto.status();
        boolean allowed = user.getRole() == Role.ADMIN ? isValidTransition(from, to) : isAllowedForActor(from, to, isProvider, isClient);
        if (!allowed) throw new InvalidTransitionException("Não é possível mudar de " + from + " para " + to + ".");
        request.changeStatus(to);
        return ServiceRequestResponse.from(request);
    }

    private boolean isValidTransition(ServiceRequestStatus from, ServiceRequestStatus to) {
        return switch (from) {
            case PENDING -> to == ServiceRequestStatus.ACCEPTED || to == ServiceRequestStatus.CANCELLED;
            case ACCEPTED -> to == ServiceRequestStatus.IN_PROGRESS || to == ServiceRequestStatus.CANCELLED;
            case IN_PROGRESS -> to == ServiceRequestStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    private boolean isAllowedForActor(ServiceRequestStatus from, ServiceRequestStatus to, boolean isProvider, boolean isClient) {
        if (!isValidTransition(from, to)) return false;
        return switch (from) {
            case PENDING -> to == ServiceRequestStatus.CANCELLED ? (isProvider || isClient) : isProvider;
            case ACCEPTED -> to == ServiceRequestStatus.CANCELLED ? (isProvider || isClient) : isProvider;
            case IN_PROGRESS -> isProvider;
            default -> false;
        };
    }

    private boolean isProvider(ServiceRequest request, UserAccount user) { return request.getService().getProvider().getId().equals(user.getId()); }
    private boolean isClient(ServiceRequest request, UserAccount user) { return request.getClient().getId().equals(user.getId()); }
    private ServiceRequest get(Long id) { return requests.findById(id).orElseThrow(() -> new ResourceNotFoundException("Solicitação não encontrada: " + id)); }
}
