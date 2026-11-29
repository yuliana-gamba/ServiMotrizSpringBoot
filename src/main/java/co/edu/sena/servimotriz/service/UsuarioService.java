package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla usuarios (antes: UsuarioDAO).
 * La clave se guarda y se compara tal cual (texto plano), igual que en tu proyecto de NetBeans.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    /**
     * Busca un usuario por su correo, sin validar la clave. Devuelve null si no existe.
     */
    public Usuario consultarUsuario(String correo) {
        return repository.findByCorreo(correo).orElse(null);
    }

    /** Lista todos los usuarios registrados (ordenados por nombre y apellido). */
    public List<Usuario> listarUsuarios() {
        return repository.findAllByOrderByNombreAscApellidoAsc();
    }

    /** Busca un usuario por su id, para precargar el formulario de edición. Devuelve null si no existe. */
    public Usuario consultarUsuarioPorId(int idUsuario) {
        return repository.findById(idUsuario).orElse(null);
    }

    /** INSERT de un usuario nuevo. No envía "estado": MySQL pone el valor por defecto. */
    public boolean insertarUsuario(Usuario miUsuario) {
        try {
            miUsuario.setIdUsuario(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miUsuario);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza los datos de perfil de un usuario. NO toca la contraseña (para eso está actualizarClave),
     * ni la fecha de vencimiento de la clave, ni el estado: igual que el UPDATE del UsuarioDAO.
     */
    public boolean actualizarUsuario(Usuario miUsuario) {
        try {
            Usuario existente = repository.findById(miUsuario.getIdUsuario()).orElse(null);
            if (existente != null) {
                existente.setNumeroIdentificacion(miUsuario.getNumeroIdentificacion());
                existente.setNombre(miUsuario.getNombre());
                existente.setApellido(miUsuario.getApellido());
                existente.setFechaNacimiento(miUsuario.getFechaNacimiento());
                existente.setTelefono(miUsuario.getTelefono());
                existente.setCorreo(miUsuario.getCorreo());
                existente.setDireccion(miUsuario.getDireccion());
                existente.setAutorizacionDatos(miUsuario.getAutorizacionDatos());
                existente.setGenerosIdGenero(miUsuario.getGenerosIdGenero());
                existente.setTiposIdentificacionesIdTipoIdentificacion(miUsuario.getTiposIdentificacionesIdTipoIdentificacion());
                existente.setRolesIdRol(miUsuario.getRolesIdRol());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cambia la contraseña de un usuario (identificado por correo). La recibe y la guarda tal cual,
     * igual que en el login. La usan "Recuperar contraseña" o un posible reseteo del Administrador.
     */
    public boolean actualizarClave(String correo, String nuevaClave) {
        try {
            Usuario existente = repository.findByCorreo(correo).orElse(null);
            if (existente == null) {
                return false;
            }
            existente.setClave(nuevaClave);
            repository.save(existente);
            return true;
        } catch (Exception e) {
            System.out.println("Error al actualizar la clave: " + e.getMessage());
            return false;
        }
    }

    /**
     * Verifica que exista un usuario activo con ese correo Y ese número de identificación.
     * Se usa para confirmar identidad antes de dejar recuperar la contraseña.
     */
    public boolean verificarIdentidadParaRecuperacion(String correo, String numeroIdentificacion) {
        try {
            return repository.existsByCorreoAndNumeroIdentificacionAndEstadoTrue(correo, numeroIdentificacion);
        } catch (Exception e) {
            System.out.println("Error al verificar identidad: " + e.getMessage());
            return false;
        }
    }

    public boolean inactivarUsuario(int id) {
        return cambiarEstado(id, false, "Error al inactivar usuario: ");
    }

    public boolean activarUsuario(int id) {
        return cambiarEstado(id, true, "Error al activar usuario: ");
    }

    /** UPDATE usuarios SET estado = ? WHERE id_usuario = ?  (true solo si el usuario existe). */
    private boolean cambiarEstado(int id, boolean estado, String mensajeError) {
        try {
            Usuario existente = repository.findById(id).orElse(null);
            if (existente == null) {
                return false;
            }
            existente.setEstado(estado);
            repository.save(existente);
            return true;
        } catch (Exception e) {
            System.out.println(mensajeError + e.getMessage());
            return false;
        }
    }

    public boolean eliminarUsuario(int idUsuario) {
        try {
            repository.deleteById(idUsuario);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Valida el login (clave en texto plano, sin hash): true solo si el correo existe,
     * la cuenta está activa y la clave coincide.
     */
    public boolean validarUsuario(String correo, String clave) {
        if (correo == null || clave == null) {
            return false;
        }
        correo = correo.trim();

        Usuario usuario = repository.findByCorreo(correo).orElse(null);
        if (usuario == null) {
            System.out.println("LOGIN: no existe un usuario con el correo '" + correo + "'.");
            return false;
        }
        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            System.out.println("LOGIN: el usuario '" + correo + "' está inactivo.");
            return false;
        }
        String guardada = usuario.getClave();
        boolean esValido = guardada != null && guardada.equals(clave);
        if (!esValido) {
            System.out.println("LOGIN: clave incorrecta para '" + correo + "' (la guardada tiene "
                    + (guardada == null ? 0 : guardada.length()) + " caracteres, la escrita "
                    + clave.length() + ").");
        }
        return esValido;
    }
}
