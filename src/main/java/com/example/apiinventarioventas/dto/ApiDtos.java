package com.example.apiinventarioventas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ApiDtos {

    private ApiDtos() {}

    public record ProductoRequest(@NotBlank @Size(max = 255) String nombre,
                                  @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal precio,
                                  @NotNull @PositiveOrZero Integer stock) {
    }

    public record ProductoResponse(Long id,
                                   String nombre,
                                   BigDecimal precio,
                                   int stock,
                                   boolean activo) {
    }

    public record ItemRequest(@NotNull @Positive Long productoId,
                              @NotNull @Min(1) Integer cantidad) {
    }

    public record VentaRequest(@NotEmpty List<@NotNull @Valid ItemRequest> items) {
    }

    public record ItemResponse(Long productoId,
                               String nombre,
                               int cantidad,
                               BigDecimal precioUnitario,
                               BigDecimal subtotal) {
    }

    public record VentaResponse(Long id,
                                Instant fecha,
                                BigDecimal total,
                                List<ItemResponse> items) {
    }

    public record Pagina<T>(List<T> content,
                            int page,
                            int size,
                            long totalElements,
                            int totalPages) {
    }

    public record LoginRequest(@NotBlank String username,
                               @NotBlank String password) {
    }

    public record TokenResponse(String accessToken,
                                String tokenType,
                                long expiresIn) {
    }
}
