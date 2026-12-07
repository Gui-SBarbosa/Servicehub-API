package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.model.ServiceRequestStatus;
import com.servicehub.servicehub_api.service.ReviewService;
import com.servicehub.servicehub_api.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Tag(name = "Solicitações de serviço", description = "Ciclo de contratação de um serviço, do pedido à conclusão")
@RestController @RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {
    private final ServiceRequestService service; private final ReviewService reviewService;
    public ServiceRequestController(ServiceRequestService service, ReviewService reviewService) { this.service = service; this.reviewService = reviewService; }

    @Operation(summary = "Contrata um serviço", description = "Usuários CLIENT ou PROVIDER podem contratar; ninguém contrata o próprio serviço.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitação criada"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "ADMIN não pode abrir ordens", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Serviço inativo ou do próprio usuário", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasAnyRole('CLIENT','PROVIDER')")
    @PostMapping public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody ServiceRequestCreateRequest request, UriComponentsBuilder uriBuilder) {
        ServiceRequestResponse created = service.create(request);
        return ResponseEntity.created(uriBuilder.path("/api/v1/service-requests/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @Operation(summary = "Lista as solicitações do usuário autenticado", description = "Só as ordens em que o usuário é cliente ou prestador (ADMIN vê todas). Filtros: status, role=client|provider.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Página de solicitações"))
    @GetMapping public Page<ServiceRequestResponse> list(
            @RequestParam(required = false) ServiceRequestStatus status,
            @RequestParam(required = false) String role,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.list(status, role, pageable);
    }

    @Operation(summary = "Busca uma solicitação por id", description = "Somente o cliente da ordem, o prestador do serviço ou um ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitação encontrada"),
            @ApiResponse(responseCode = "403", description = "Usuário não participa desta solicitação", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}") public ServiceRequestResponse getById(@PathVariable Long id) { return service.getById(id); }

    @Operation(summary = "Atualiza o status de uma solicitação", description = "Valida a máquina de estados (seção 4) e a autorização entre cliente, prestador e admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não participa desta solicitação", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Transição de status inválida", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}/status") public ServiceRequestResponse updateStatus(@PathVariable Long id, @Valid @RequestBody ServiceRequestStatusRequest request) { return service.updateStatus(id, request); }

    @Operation(summary = "Avalia uma solicitação concluída", description = "Somente o cliente da ordem, só após COMPLETED, uma única vez.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação registrada"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é o cliente da solicitação", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Solicitação não concluída ou já avaliada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/reviews") public ResponseEntity<ReviewResponse> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request, UriComponentsBuilder uriBuilder) {
        ReviewResponse created = reviewService.create(id, request);
        return ResponseEntity.created(uriBuilder.path("/api/v1/reviews/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }
}
