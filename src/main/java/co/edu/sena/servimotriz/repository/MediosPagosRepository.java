package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.MediosPagos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface MediosPagosRepository extends JpaRepository<MediosPagos, Integer> {

    List<MediosPagos> findAllByOrderByDescripcionMedioPagoAsc();
}
