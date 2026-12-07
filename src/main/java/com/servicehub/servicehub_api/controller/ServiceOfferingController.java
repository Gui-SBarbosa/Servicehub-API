package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.service.ServiceOfferingService;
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
import org.springframework.web.util.UriComponentsBuilder;

@Tag(name = "Serviços", description = "Catálogo de serviços publicados pelos prestadores")
@RestController @RequestMapping("/api/v1/services")
public class ServiceOfferingController {
    private final ServiceOfferingService service; public ServiceOfferingController(ServiceOfferingService service) { this.service = service; }

    @Operation(summary = "Lista serviços ativos", description = "Lista paginada de serviços publicados e ativos, visível sem autenticação.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Página de serviços"))
    @GetMapping public Page<ServiceOfferingResponse> findAll(@PageableDefault(size = 20, sort = "id") Pageable pageable) { return service.findPublic(pageable); }

    @Operation(summary = "Busca um serviço por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço encontrado"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}") public ServiceOfferingResponse findById(@Parameter(description = "Id do serviço") @PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Lista os serviços do prestador autenticado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Página de serviços do prestador"))
    @PreAuthorize("hasRole('PROVIDER')")
    @GetMapping("/mine") public Page<ServiceOfferingResponse> mine(@PageableDefault(size = 20, sort = "id") Pageable pageable) { return service.mine(pageable); }

    @Operation(summary = "Publica um novo serviço", description = "Somente usuários com papel PROVIDER podem publicar.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Serviço criado"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário sem papel PROVIDER", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('PROVIDER')")
    @PostMapping public ResponseEntity<ServiceOfferingResponse> create(@Valid @RequestBody ServiceOfferingRequest request, UriComponentsBuilder uriBuilder) {
        ServiceOfferingResponse created = service.create(request);
        return ResponseEntity.created(uriBuilder.path("/api/v1/services/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @Operation(summary = "Atualiza um serviço existente", description = "Somente o prestador dono do serviço ou um ADMIN pode atualizar.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço atualizado"),
            @ApiResponse(responseCode = "403", description = "Usuário não é o dono do serviço nem ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}") public ServiceOfferingResponse update(@PathVariable Long id, @Valid @RequestBody ServiceOfferingRequest request) { return service.update(id, request); }

    @Operation(summary = "Desativa um serviço (exclusão lógica)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Serviço desativado"),
            @ApiResponse(responseCode = "403", description = "Usuário não é o dono do serviço nem ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deactivate(@PathVariable Long id) { service.deactivate(id); }
}
