package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.UserResponse;
import com.servicehub.servicehub_api.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Usuários", description = "Dados do usuário autenticado")
@RestController @RequestMapping("/api/v1/users")
public class UserController {
    private final CurrentUserService current; public UserController(CurrentUserService current) { this.current = current; }

    @Operation(summary = "Retorna o usuário autenticado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Usuário autenticado"))
    @GetMapping("/me") public UserResponse me() { return UserResponse.from(current.get()); }
}
