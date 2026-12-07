package com.servicehub.servicehub_api.service;
import com.servicehub.servicehub_api.exception.UnauthorizedException;
import com.servicehub.servicehub_api.model.UserAccount;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
@Service
public class CurrentUserService {
    public UserAccount get() {
        UserAccount user = getOrNull();
        if (user == null) throw new UnauthorizedException("Usuário não autenticado");
        return user;
    }
    public UserAccount getOrNull() {
        Object principal = SecurityContextHolder.getContext().getAuthentication() == null ? null : SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal instanceof UserAccount user ? user : null;
    }
}
