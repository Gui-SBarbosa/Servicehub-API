package com.servicehub.servicehub_api.service;
import com.servicehub.servicehub_api.dto.UserResponse;
import com.servicehub.servicehub_api.dto.UserUpdateRequest;
import com.servicehub.servicehub_api.exception.BusinessConflictException;
import com.servicehub.servicehub_api.exception.ForbiddenException;
import com.servicehub.servicehub_api.exception.ResourceNotFoundException;
import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.model.ServiceRequestStatus;
import com.servicehub.servicehub_api.model.UserAccount;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.repository.ServiceRequestRepository;
import com.servicehub.servicehub_api.repository.UserAccountRepository;
import com.servicehub.servicehub_api.util.InputSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.EnumSet;
import java.util.Set;

@Service @Transactional
public class UserService {
    private static final Set<ServiceRequestStatus> ACTIVE_STATUSES = EnumSet.of(ServiceRequestStatus.PENDING, ServiceRequestStatus.ACCEPTED, ServiceRequestStatus.IN_PROGRESS);

    private final UserAccountRepository users;
    private final ServiceRequestRepository requests;
    private final ServiceOfferingRepository services;
    private final CurrentUserService current;

    public UserService(UserAccountRepository users, ServiceRequestRepository requests, ServiceOfferingRepository services, CurrentUserService current) {
        this.users = users; this.requests = requests; this.services = services; this.current = current;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> list(Pageable pageable) { return users.findAll(pageable).map(UserResponse::from); }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) { return UserResponse.from(authorizeOwnerOrAdmin(get(id))); }

    public UserResponse update(Long id, UserUpdateRequest dto) {
        UserAccount user = authorizeOwnerOrAdmin(get(id));
        user.update(InputSanitizer.text(dto.fullName()), InputSanitizer.text(dto.phone()), InputSanitizer.html(dto.bio()), InputSanitizer.text(dto.avatarUrl()));
        return UserResponse.from(user);
    }

    public UserResponse updateRole(Long id, Role role) {
        UserAccount target = get(id);
        UserAccount admin = current.get();
        if (target.getId().equals(admin.getId())) throw new BusinessConflictException("Você não pode alterar seu próprio papel");
        if (target.getRole() == Role.ADMIN && role != Role.ADMIN && users.countByRoleAndActiveTrue(Role.ADMIN) <= 1) throw new BusinessConflictException("Não é possível remover o último administrador");
        target.changeRole(role);
        return UserResponse.from(target);
    }

    public UserResponse updateActive(Long id, boolean active) {
        UserAccount target = get(id);
        UserAccount admin = current.get();
        if (target.getId().equals(admin.getId())) throw new BusinessConflictException("Você não pode desativar sua própria conta");
        if (!active) deactivate(target); else target.activate();
        return UserResponse.from(target);
    }

    public void delete(Long id) {
        UserAccount target = get(id);
        UserAccount admin = current.get();
        if (target.getId().equals(admin.getId())) throw new BusinessConflictException("Você não pode excluir sua própria conta");
        deactivate(target);
    }

    private void deactivate(UserAccount target) {
        if (target.getRole() == Role.ADMIN && users.countByRoleAndActiveTrue(Role.ADMIN) <= 1) throw new BusinessConflictException("Não é possível desativar o último administrador");
        boolean hasActiveOrders = requests.existsByClientIdAndStatusIn(target.getId(), ACTIVE_STATUSES) || requests.existsByServiceProviderIdAndStatusIn(target.getId(), ACTIVE_STATUSES);
        if (hasActiveOrders) throw new BusinessConflictException("Usuário possui solicitações de serviço ativas");
        target.deactivate();
        services.deactivateAllByProviderId(target.getId());
    }

    private UserAccount authorizeOwnerOrAdmin(UserAccount target) {
        UserAccount requester = current.get();
        if (requester.getRole() != Role.ADMIN && !requester.getId().equals(target.getId())) throw new ForbiddenException("Você só pode acessar os próprios dados");
        return target;
    }

    private UserAccount get(Long id) { return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + id)); }
}
