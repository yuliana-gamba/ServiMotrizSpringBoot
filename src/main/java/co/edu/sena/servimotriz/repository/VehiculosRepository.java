package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.dto.VehiculoConMarca;
import co.edu.sena.servimotriz.entity.Vehiculos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface VehiculosRepository extends JpaRepository<Vehiculos, Integer> {


    List<Vehiculos> findAllByOrderByPlacaAsc();


    boolean existsByPlacaAndIdVehiculoNot(String placa, Integer excluirId);


    @Query("select new co.edu.sena.servimotriz.dto.VehiculoConMarca(v.idVehiculo, v.fechaRegVehi, v.color, v.modelo, v.placa, "
            + "v.marcasIdMarca, v.usuariosIdUsuario, m.descripcionMarca) "
            + "from Vehiculos v join Marcas m on v.marcasIdMarca = m.idMarca order by v.placa")
    List<VehiculoConMarca> listarConMarca();
}
