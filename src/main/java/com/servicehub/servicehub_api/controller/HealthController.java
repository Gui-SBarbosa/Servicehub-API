package com.servicehub.servicehub_api.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@Tag(name = "Saúde", description = "Verificação simples de disponibilidade da API")
@RestController
public class HealthController {
    @Operation(summary = "Verifica se a API está no ar")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "API disponível"))
    @GetMapping("/health") public ResponseEntity<Map<String, String>> health() { return ResponseEntity.ok(Map.of("status", "UP")); }
}
