package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.service.AuthService;
import com.servicehub.servicehub_api.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Tag(name = "Autenticação", description = "Cadastro e login de clientes e prestadores")
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService service; private final CurrentUserService current;
    public AuthController(AuthService service, CurrentUserService current) { this.service = service; this.current = current; }

    @Operation(summary = "Cadastra um novo usuário", description = "A senha nunca é retornada na resposta.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/register") public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request, UriComponentsBuilder uriBuilder) {
        UserResponse created = service.register(request);
        return ResponseEntity.created(uriBuilder.path("/api/v1/users/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @Operation(summary = "Autentica um usuário", description = "Retorna um token JWT válido para as próximas requisições.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticado com sucesso"),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos, ou conta desativada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request) { return service.login(request); }

    @Operation(summary = "Retorna o usuário autenticado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Usuário autenticado"))
    @GetMapping("/me") public UserResponse me() { return UserResponse.from(current.get()); }
}
