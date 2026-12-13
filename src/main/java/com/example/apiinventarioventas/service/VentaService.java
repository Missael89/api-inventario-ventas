package com.example.apiinventarioventas.service;

import com.example.apiinventarioventas.dto.ApiDtos.*;
import com.example.apiinventarioventas.entity.Producto;
import com.example.apiinventarioventas.entity.Venta;
import com.example.apiinventarioventas.error.ApiException;
import com.example.apiinventarioventas.repository.ProductoRepository;
import com.example.apiinventarioventas.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;

@Service
public class VentaService {

    private ProductoRepository productoRepository;
    private VentaRepository ventaRepository;

    public VentaService(ProductoRepository productoRepository, VentaRepository ventaRepository) {
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
    }

    @Transactional
    public VentaResponse registrar(VentaRequest request) {

        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw ApiException.badRequest("Items obligatorios");
        }

        var ids = new HashSet<Long>();

        for (var item : request.items()) {
            if (item == null || item.productoId() == null || item.productoId() < 1 || item.cantidad() == null || item.cantidad() < 1) {
                throw ApiException.badRequest("Item inválido");
            }

            if (!ids.add(item.productoId())) {
                throw ApiException.badRequest("Producto repetido: " + item.productoId());
            }
        }

        var orden = request.items().stream().sorted(Comparator.comparing(ItemRequest::productoId)).toList();
        var locked = new LinkedHashMap<Long, Producto>();
        BigDecimal total = BigDecimal.ZERO.setScale(2);

        for (var item : orden) {
            var producto = productoRepository.findForUpdate(item.productoId()).orElseThrow(() -> ApiException.notFound("Producto inexistente: " + item.productoId()));

            if (!producto.isActivo()) {
                throw ApiException.conflict("Producto inactivo: " + item.productoId());
            }

            if (producto.getStock() < item.cantidad()) {
                throw ApiException.conflict("Stock insuficiente: " + item.productoId());
            }

            locked.put(item.productoId(), producto);
            total = total.add(subtotal(producto.getPrecio(), item.cantidad()));
        }

        if (total.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw ApiException.badRequest("Total fuera del rango monetario");
        }

        var venta = new Venta();
        venta.setTotal(total);

        for (var item : request.items()) {
            var p = locked.get(item.productoId());
            p.descontar(item.cantidad());
            venta.agregar(p, item.cantidad());
        }

        return map(ventaRepository.saveAndFlush(venta));
    }

    @Transactional(readOnly = true)
    public VentaResponse consultar(Long id) {
        return map(ventaRepository.findById(id).orElseThrow(() -> ApiException.notFound("Venta inexistente: " + id)));
    }

    private BigDecimal subtotal(BigDecimal precio, int cantidad) {
        return precio.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    private VentaResponse map(Venta v) {
        return new VentaResponse(v.getId(), v.getFecha(), v.getTotal(), v
                .getItems()
                .stream()
                .map(d -> new ItemResponse(d.getProducto().getId(), d.getProducto().getNombre(),
                        d.getCantidad(), d.getPrecioUnitario(), subtotal(d.getPrecioUnitario(), d.getCantidad())))
                .toList());
    }
}
