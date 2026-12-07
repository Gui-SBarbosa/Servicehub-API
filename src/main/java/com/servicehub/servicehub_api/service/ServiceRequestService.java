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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
@Service @Transactional
public class ServiceRequestService {
    private static final Set<String> ALLOWED_SORT = Set.of("id", "status", "scheduledAt", "totalPrice", "createdAt");
    private final ServiceRequestRepository requests; private final ServiceOfferingRepository services; private final CurrentUserService current;
    public ServiceRequestService(ServiceRequestRepository requests, ServiceOfferingRepository services, CurrentUserService current) { this.requests = requests; this.services = services; this.current = current; }
    public ServiceRequestResponse create(ServiceRequestCreateRequest dto) { UserAccount client = current.get(); if (client.getRole() != Role.CLIENT) throw new ForbiddenException("Somente empresas clientes podem contratar serviços"); ServiceOffering service = services.findById(dto.serviceId()).orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado: " + dto.serviceId())); if (!service.isActive()) throw new BusinessConflictException("Este serviço não está disponível"); return ServiceRequestResponse.from(requests.save(new ServiceRequest(service, client, dto.scheduledAt(), InputSanitizer.html(dto.notes())))); }
    @Transactional(readOnly = true) public Page<ServiceRequestResponse> mine(Pageable pageable) { UserAccount user = current.get(); return requests.findByClientId(user.getId(), SortSanitizer.restrict(pageable, ALLOWED_SORT)).map(ServiceRequestResponse::from); }
    @Transactional(readOnly = true) public Page<ServiceRequestResponse> providerRequests(Pageable pageable) { UserAccount user = current.get(); if (user.getRole() != Role.PROVIDER) throw new ForbiddenException("Somente prestadores acessam esta rota"); return requests.findByServiceProviderId(user.getId(), SortSanitizer.restrict(pageable, ALLOWED_SORT)).map(ServiceRequestResponse::from); }
    public ServiceRequestResponse updateStatus(Long id, ServiceRequestStatusRequest dto) { ServiceRequest request = get(id); UserAccount user = current.get(); boolean providerOwnsService = user.getRole() == Role.PROVIDER && request.getService().getProvider().getId().equals(user.getId()); boolean clientOwnsRequest = user.getRole() == Role.CLIENT && request.getClient().getId().equals(user.getId()); if (user.getRole() != Role.ADMIN && !providerOwnsService && !clientOwnsRequest) throw new ForbiddenException("Você não pode atualizar esta solicitação"); if (clientOwnsRequest && dto.status() != ServiceRequestStatus.CANCELLED) throw new ForbiddenException("O cliente só pode cancelar uma solicitação"); validateTransition(request.getStatus(), dto.status()); request.changeStatus(dto.status()); return ServiceRequestResponse.from(request); }
    private void validateTransition(ServiceRequestStatus from, ServiceRequestStatus to) { if (from == to) return; boolean valid = switch (from) { case PENDING -> to == ServiceRequestStatus.ACCEPTED || to == ServiceRequestStatus.CANCELLED; case ACCEPTED -> to == ServiceRequestStatus.IN_PROGRESS || to == ServiceRequestStatus.CANCELLED; case IN_PROGRESS -> to == ServiceRequestStatus.COMPLETED; case COMPLETED, CANCELLED -> false; }; if (!valid) throw new InvalidTransitionException("Não é possível mudar de " + from + " para " + to + "."); }
    private ServiceRequest get(Long id) { return requests.findById(id).orElseThrow(() -> new ResourceNotFoundException("Solicitação não encontrada: " + id)); }
}
