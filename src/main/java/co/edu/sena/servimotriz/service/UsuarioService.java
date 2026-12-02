package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UsuarioService {

    private final UsuarioRepository repository;


    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }


    public Usuario consultarUsuario(String correo) {
        return repository.findByCorreo(correo).orElse(null);
    }


    public List<Usuario> listarUsuarios() {
        return repository.findAllByOrderByNombreAscApellidoAsc();
    }


    public Usuario consultarUsuarioPorId(int idUsuario) {
        return repository.findById(idUsuario).orElse(null);
    }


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
