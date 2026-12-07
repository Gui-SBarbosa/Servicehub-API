package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.model.ServiceCategory;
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

import java.math.BigDecimal;

@Tag(name = "Serviços", description = "Catálogo de serviços publicados pelos prestadores")
@RestController @RequestMapping("/api/v1/services")
public class ServiceOfferingController {
    private final ServiceOfferingService service; public ServiceOfferingController(ServiceOfferingService service) { this.service = service; }

    @Operation(summary = "Lista serviços ativos", description = "Lista paginada de serviços publicados e ativos, visível sem autenticação. Filtros: category, providerId, minPrice, maxPrice, q (busca no título).")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Página de serviços"))
    @GetMapping public Page<ServiceOfferingResponse> findAll(
            @RequestParam(required = false) ServiceCategory category,
            @RequestParam(required = false) Long providerId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.findPublic(category, providerId, minPrice, maxPrice, q, pageable);
    }

    @Operation(summary = "Busca um serviço por id", description = "Serviço inativo responde 404 ao público; dono e ADMIN continuam vendo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço encontrado"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado ou inativo para quem não é dono/ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}") public ServiceOfferingResponse findById(@Parameter(description = "Id do serviço") @PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Lista as avaliações de um serviço")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de avaliações"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}/reviews") public Page<ReviewResponse> reviews(@PathVariable Long id, @PageableDefault(size = 20, sort = "id") Pageable pageable) { return service.reviews(id, pageable); }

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

    @Operation(summary = "Atualiza um serviço existente", description = "Somente o prestador dono do serviço ou um ADMIN pode atualizar. Aceita os mesmos campos da criação, mais active.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço atualizado"),
            @ApiResponse(responseCode = "403", description = "Usuário não é o dono do serviço nem ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "active=false com ordens ativas", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}") public ServiceOfferingResponse update(@PathVariable Long id, @Valid @RequestBody ServiceOfferingRequest request) { return service.update(id, request); }

    @Operation(summary = "Desativa um serviço (exclusão lógica)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Serviço desativado"),
            @ApiResponse(responseCode = "403", description = "Usuário não é o dono do serviço nem ADMIN", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Serviço com ordens ativas", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deactivate(@PathVariable Long id) { service.deactivate(id); }
}
