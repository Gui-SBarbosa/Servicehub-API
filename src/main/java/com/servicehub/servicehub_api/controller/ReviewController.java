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
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Avaliações", description = "Avaliação de uma solicitação de serviço concluída")
@RestController @RequestMapping("/api/v1/reviews")
public class ReviewController {
    private final ReviewService service; public ReviewController(ReviewService service) { this.service = service; }

    @Operation(summary = "Avalia uma solicitação concluída", description = "No máximo uma avaliação por solicitação, e somente após a conclusão.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação registrada"),
            @ApiResponse(responseCode = "400", description = "Payload inválido ou regra de negócio violada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ReviewResponse create(@Valid @RequestBody ReviewRequest request) { return service.create(request); }
}
