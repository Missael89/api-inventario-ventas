package com.example.apiinventarioventas.service;

import com.example.apiinventarioventas.dto.ApiDtos.*;
import com.example.apiinventarioventas.entity.Producto;
import com.example.apiinventarioventas.entity.Venta;
import com.example.apiinventarioventas.error.ApiException;
import com.example.apiinventarioventas.repository.ProductoRepository;
import com.example.apiinventarioventas.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VentaServiceTest {

    @Mock
    ProductoRepository productoRepository;

    @Mock
    VentaRepository ventaRepository;

    @InjectMocks
    VentaService ventaService;

    private Producto producto(int stock) {
        Producto producto = new Producto("Teclado", new BigDecimal("50.00"), stock);
        return producto;
    }

    private VentaRequest request(int cantidad) {
        VentaRequest ventaRequest = new VentaRequest(List.of(new ItemRequest(1L, cantidad)));
        return ventaRequest;
    }

    @Test
    void ventaExitosa() {
        var producto = producto(5);
        when(productoRepository.findForUpdate(1L)).thenReturn(Optional.of(producto));
        when(ventaRepository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        var result = ventaService.registrar(request(2));
        assertEquals(new BigDecimal("100.00"), result.total());
        assertEquals(3, producto.getStock());
    }

    @Test
    void stockInsuficiente() {
        var producto = producto(1);
        when(productoRepository.findForUpdate(1L)).thenReturn(Optional.of(producto));
        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ApiException.class, () -> ventaService.registrar(request(2))).getStatus());
        assertEquals(1, producto.getStock());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void productoInactivo() {
        var producto = producto(5);
        producto.activar(false);
        when(productoRepository.findForUpdate(1L)).thenReturn(Optional.of(producto));
        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ApiException.class, () -> ventaService.registrar(request(1))).getStatus());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void productoInexistente() {
        when(productoRepository.findForUpdate(1L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ApiException.class, () -> ventaService.registrar(request(1))).getStatus());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void precioVigentePersistido() {
        var producto = producto(5);
        producto.actualizar("Teclado", new BigDecimal("79.99"), 5);
        when(productoRepository.findForUpdate(1L)).thenReturn(Optional.of(producto));
        when(ventaRepository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        ventaService.registrar(request(1));
        var captor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository).saveAndFlush(captor.capture());
        producto.actualizar("Teclado", new BigDecimal("99.00"), 4);
        assertEquals(new BigDecimal("79.99"), captor.getValue().getItems().get(0).getPrecioUnitario());
    }

    @Test
    void duplicados() {
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ApiException.class,
                () -> ventaService.registrar(new VentaRequest(List.of(new ItemRequest(1L, 1), new ItemRequest(1L, 2)))))
                .getStatus());
        verifyNoInteractions(productoRepository, ventaRepository);
    }

    @Test
    void segundaLineaFalla() {
        var producto = producto(5);
        when(productoRepository.findForUpdate(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.findForUpdate(2L)).thenReturn(Optional.empty());
        assertThrows(ApiException.class,
                () -> ventaService.registrar(new VentaRequest(List.of(new ItemRequest(1L, 2), new ItemRequest(2L, 1)))));
        assertEquals(5, producto.getStock());
        verifyNoInteractions(ventaRepository);
    }
}
