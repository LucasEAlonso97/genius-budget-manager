package com.genius.budgetmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta estándar de error de la API")
public record ErrorResponse(
    @Schema(description = "Mensaje descriptivo del error", example = "Campaña no encontrada")
    String error
) {}

/*Se creó el DTO ErrorResponse para tipar las respuestas de error (400/404) en Swagger y reemplazar el uso genérico de java.util.Map en los controllers.*/