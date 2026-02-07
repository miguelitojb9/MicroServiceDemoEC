package com.productService.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta de error estandarizada")
public class ErrorResponse {

    @Schema(description = "Timestamp del error", example = "2026-02-07 16:07:42")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    @Schema(description = "Código HTTP de estado", example = "400")
    private Integer status;

    @Schema(description = "Tipo de error", example = "Bad Request")
    private String error;

    @Schema(description = "Mensaje de error legible para humanos",
            example = "El campo 'nombre' es requerido")
    private String message;

    @Schema(description = "Endpoint donde ocurrió el error",
            example = "/api/v1/products")
    private String path;

    @Schema(description = "ID único del error para tracking",
            example = "ERR-A1B2C3D4")
    private String errorId;

    @Schema(description = "Detalles adicionales del error (dependen del tipo de error)")
    private Map<String, Object> details;

    @Schema(description = "Sugerencias para resolver el error",
            example = "Verifique que el campo 'email' tenga un formato válido")
    private String suggestion;
}