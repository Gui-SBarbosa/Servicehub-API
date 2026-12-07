package com.servicehub.servicehub_api.config;

import com.servicehub.servicehub_api.model.Role;
import com.servicehub.servicehub_api.model.UserAccount;
import com.servicehub.servicehub_api.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminBootstrap(UserAccountRepository users, PasswordEncoder encoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password,
            @Value("${app.admin.full-name:Administrador}") String fullName) {
        this.users = users;
        this.encoder = encoder;
        this.email = email == null ? "" : email.trim().toLowerCase();
        this.password = password == null ? "" : password;
        this.fullName = fullName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) return;
        if (users.existsByEmail(email)) return;
        users.save(new UserAccount(fullName, email, encoder.encode(password), Role.ADMIN, null, null, null));
        log.info("Admin inicial criado a partir de variáveis de ambiente: {}", email);
    }
}
