package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla usuarios (antes: UsuarioDAO).
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /** SELECT ... FROM usuarios WHERE correo = ? */
    Optional<Usuario> findByCorreo(String correo);

    /** SELECT ... FROM usuarios ORDER BY nombre, apellido */
    List<Usuario> findAllByOrderByNombreAscApellidoAsc();

    /** Recuperar contraseña: existe un usuario ACTIVO con ese correo Y ese número de identificación. */
    boolean existsByCorreoAndNumeroIdentificacionAndEstadoTrue(String correo, String numeroIdentificacion);
}
