package com.servicehub.servicehub_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "Saúde", description = "Verificação simples de disponibilidade da API")
@RestController @RequestMapping("/api/v1/info")
public class InfoController {
    @Operation(summary = "Informações básicas da API")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "API disponível"))
    @GetMapping public Map<String, String> info() {
        return Map.of("status", "OK", "version", "v1", "message", "ServiceHub API operacional");
    }
}
