package com.example.apiinventarioventas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "VENTAS")
@Getter
@Setter
@NoArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="fecha", nullable = false)
    private Instant fecha = Instant.now();

    @Column(name="total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<DetalleVenta> items = new ArrayList<>();

    public void agregar(Producto p, int cantidad) {
        items.add(new DetalleVenta(this, p, cantidad, p.getPrecio()));
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleVenta> getItems() {

        return items;
    }
}
