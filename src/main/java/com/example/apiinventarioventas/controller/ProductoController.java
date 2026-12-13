package com.example.apiinventarioventas.controller;

import com.example.apiinventarioventas.dto.ApiDtos.*;
import com.example.apiinventarioventas.service.ProductoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;
    
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        var productoResponse = productoService.crear(request);
        return ResponseEntity.ok(productoResponse);
    }

    @GetMapping
    public Pagina<ProductoResponse> listar(@RequestParam(defaultValue = "0") @Min(0) int page,
                                           @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                                           @RequestParam(required = false) Boolean activo) {
        return productoService.listar(page, size, activo);
    }

    @GetMapping("/{id}")
    public ProductoResponse consultar(@PathVariable Long id) {
        return productoService.consultar(id);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.activar(id, false);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activar")
    public ProductoResponse activar(@PathVariable Long id) {
        return productoService.activar(id, true);
    }
}
