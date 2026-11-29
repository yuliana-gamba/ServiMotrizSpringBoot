package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.MediosPagos;
import co.edu.sena.servimotriz.repository.MediosPagosRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla medios_pagos (antes: MediosPagosDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class MediosPagosService {

    private final MediosPagosRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public MediosPagosService(MediosPagosRepository repository) {
        this.repository = repository;
    }

    public MediosPagos consultarMedioPago(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarMedioPago(MediosPagos miRegistro) {
        try {
            miRegistro.setIdMedioPago(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Medio de Pago: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarMedioPago(MediosPagos miRegistro) {
        try {
            MediosPagos existente = repository.findById(miRegistro.getIdMedioPago()).orElse(null);
            if (existente != null) {
                existente.setDescripcionMedioPago(miRegistro.getDescripcionMedioPago());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Medio de Pago: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarMedioPago(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Medio de Pago: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los registros, para desplegables en formularios. */
    public List<MediosPagos> listarMediosPagos() {
        return repository.findAllByOrderByDescripcionMedioPagoAsc();
    }
}
