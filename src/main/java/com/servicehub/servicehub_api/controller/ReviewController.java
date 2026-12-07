package com.servicehub.servicehub_api.controller;
import com.servicehub.servicehub_api.dto.*;
import com.servicehub.servicehub_api.service.ReviewService;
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

@Tag(name = "Avaliações", description = "Avaliação de uma solicitação de serviço concluída")
@RestController @RequestMapping("/api/v1/reviews")
public class ReviewController {
    private final ReviewService service; public ReviewController(ReviewService service) { this.service = service; }

    @Operation(summary = "Avalia uma solicitação concluída", description = "No máximo uma avaliação por solicitação, e somente após a conclusão.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação registrada"),
            @ApiResponse(responseCode = "400", description = "Payload inválido", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é o cliente da solicitação", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Solicitação não concluída ou já avaliada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request, UriComponentsBuilder uriBuilder) {
        ReviewResponse created = service.create(request);
        return ResponseEntity.created(uriBuilder.path("/api/v1/reviews/{id}").buildAndExpand(created.id()).toUri()).body(created);
    }
}
