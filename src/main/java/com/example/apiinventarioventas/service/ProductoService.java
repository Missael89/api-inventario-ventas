package com.example.apiinventarioventas.service;

import com.example.apiinventarioventas.dto.ApiDtos.*;
import com.example.apiinventarioventas.entity.Producto;
import com.example.apiinventarioventas.error.ApiException;
import com.example.apiinventarioventas.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    private Producto obtener(Long id, boolean lock) {
        return (lock ? productoRepository.findForUpdate(id) : productoRepository.findById(id))
                .orElseThrow(() -> ApiException.notFound("Producto inexistente: " + id));
    }

    private ProductoResponse map(Producto producto) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), producto.getPrecio(), producto.getStock(), producto.isActivo());
    }

    public ProductoResponse crear(ProductoRequest request) {
        return map(productoRepository.save(new Producto(request.nombre().trim(), request.precio().setScale(2, RoundingMode.HALF_UP), request.stock())));
    }

    @Transactional
    public ProductoResponse consultar(Long id) {

        return map(obtener(id, false));
    }

    @Transactional
    public Pagina<ProductoResponse> listar(int page, int size, Boolean activo) {
        var pageable = PageRequest.of(page, size, Sort.by("id"));
        var result = activo == null ? productoRepository.findAll(pageable) : productoRepository.findByActivo(activo, pageable);
        return new Pagina<>(result.map(this::map).getContent(), page, size, result.getTotalElements(),
                result.getTotalPages());
    }

    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        var producto = obtener(id, true);
        producto.actualizar(request.nombre().trim(), request.precio().setScale(2, RoundingMode.HALF_UP), request.stock());
        return map(producto);
    }

    public ProductoResponse activar(Long id, boolean activo) {
        var producto = obtener(id, true);
        producto.activar(activo);
        return map(producto);
    }
}
