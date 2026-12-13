package com.example.apiinventarioventas.controller;

import com.example.apiinventarioventas.dto.ApiDtos.*;
import com.example.apiinventarioventas.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {

        this.ventaService = ventaService;
    }

    @PostMapping
    public ResponseEntity<VentaResponse> registrar(@Valid @RequestBody VentaRequest ventaRequest) {
        var ventaResponse = ventaService.registrar(ventaRequest);
        return ResponseEntity.ok(ventaResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponse> consultar(@PathVariable Long id) {
        var ventaResponse = ventaService.consultar(id);
        return ResponseEntity.ok(ventaResponse);
    }
}
