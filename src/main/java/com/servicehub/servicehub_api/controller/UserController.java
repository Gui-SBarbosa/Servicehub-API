package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Usuários", description = "Consulta e gestão de usuários")
@RestController @RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service; public UserController(UserService service) { this.service = service; }

    @Operation(summary = "Lista usuários", description = "Somente ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de usuários"),
            @ApiResponse(responseCode = "403", description = "Usuário sem papel ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping public Page<UserResponse> list(@Parameter(hidden = true) @PageableDefault(size = 20) Pageable pageable) { return service.list(pageable); }

    @Operation(summary = "Busca um usuário por id", description = "Somente o próprio usuário ou um ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}") public UserResponse getById(@PathVariable Long id) { return service.getById(id); }

    @Operation(summary = "Atualiza dados do próprio perfil", description = "Somente o próprio usuário ou um ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}") public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) { return service.update(id, request); }

    @Operation(summary = "Altera o papel de um usuário", description = "Somente ADMIN. Não é permitido alterar o próprio papel nem remover o último ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Papel atualizado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem papel ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Operação bloqueada por regra de negócio", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/role") public UserResponse updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) { return service.updateRole(id, request.role()); }

    @Operation(summary = "Ativa ou desativa um usuário", description = "Somente ADMIN. Desativar cascateia para os serviços do usuário e é bloqueado se houver solicitações ativas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem papel ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Operação bloqueada por regra de negócio", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/active") public UserResponse updateActive(@PathVariable Long id, @Valid @RequestBody ActiveUpdateRequest request) { return service.updateActive(id, request.active()); }

    @Operation(summary = "Exclui (desativa) um usuário", description = "Somente ADMIN. Exclusão lógica; sujeita às mesmas regras de desativação.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuário excluído"),
            @ApiResponse(responseCode = "403", description = "Usuário sem papel ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Operação bloqueada por regra de negócio", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.delete(id); }
}
