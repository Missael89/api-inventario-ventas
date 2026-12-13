package com.example.apiinventarioventas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "PRODUCTOS")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name="precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name="stock", nullable = false)
    private Integer stock;

    @Column(name="activo", nullable = false)
    private boolean activo = true;

    public Producto(String nombre,BigDecimal precio,int stock){
        actualizar(nombre,precio,stock);
    }

    public void actualizar(String nombre,BigDecimal precio,int stock){
        this.nombre=nombre;this.precio=precio;this.stock=stock;
    }

    public void activar(boolean activo){

        this.activo=activo;
    }

    public void descontar(int cantidad){

        stock-=cantidad;
    }

    public boolean isActivo(){

        return activo;
    }
}
