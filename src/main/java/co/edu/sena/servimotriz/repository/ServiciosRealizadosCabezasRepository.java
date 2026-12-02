package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.ServiciosRealizadosCabezas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface ServiciosRealizadosCabezasRepository extends JpaRepository<ServiciosRealizadosCabezas, Integer> {


    @Query("select coalesce(max(c.numeroServicio), 0) + 1 from ServiciosRealizadosCabezas c")
    Integer siguienteNumeroServicio();
}
