package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Tag(name = "Solicitações de serviço", description = "Ciclo de contratação de um serviço, do pedido à conclusão")
@RestController @RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {
    private final ServiceRequestService service; public ServiceRequestController(ServiceRequestService service) { this.service = service; }

    @Operation(summary = "Contrata um serviço", description = "Somente usuários com papel CLIENT podem contratar.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitação criada"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário sem papel CLIENT", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Serviço inativo", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody ServiceRequestCreateRequest request, UriComponentsBuilder uriBuilder) {
        ServiceRequestResponse created = service.create(request);
        return ResponseEntity.created(uriBuilder.path("/api/v1/service-requests/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }

    @Operation(summary = "Lista as solicitações do cliente autenticado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Página de solicitações"))
    @GetMapping("/mine") public Page<ServiceRequestResponse> mine(@PageableDefault(size = 20, sort = "id") Pageable pageable) { return service.mine(pageable); }

    @Operation(summary = "Lista as solicitações recebidas pelo prestador autenticado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Página de solicitações"))
    @GetMapping("/provider") public Page<ServiceRequestResponse> providerRequests(@PageableDefault(size = 20, sort = "id") Pageable pageable) { return service.providerRequests(pageable); }

    @Operation(summary = "Atualiza o status de uma solicitação", description = "Valida a máquina de estados e a autorização entre cliente, prestador e admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão para esta solicitação ou transição", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Transição de status inválida", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}/status") public ServiceRequestResponse updateStatus(@PathVariable Long id, @Valid @RequestBody ServiceRequestStatusRequest request) { return service.updateStatus(id, request); }
}
