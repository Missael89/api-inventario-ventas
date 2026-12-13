package com.example.apiinventarioventas.repository;

import com.example.apiinventarioventas.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepository extends JpaRepository<Venta, Long> {
}
