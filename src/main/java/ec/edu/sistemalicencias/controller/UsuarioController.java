package ec.edu.sistemalicencias.controller;

import ec.edu.sistemalicencias.dao.UsuarioDAO;
import ec.edu.sistemalicencias.model.entities.Usuario;
import ec.edu.sistemalicencias.model.exceptions.BaseDatosException;

import java.util.List;

public class UsuarioController {

    private final UsuarioDAO usuarioDAO;

    public UsuarioController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    // LOGIN (ya lo usas en AuthController)
    public Usuario login(String username, String password) throws BaseDatosException {
        return usuarioDAO.login(username, password);
    }

    // GUARDAR / ACTUALIZAR
    public Long guardarUsuario(Usuario usuario) throws BaseDatosException {

        if (usuario.getUsername() == null || usuario.getUsername().isBlank()) {
            throw new IllegalArgumentException("El usuario no puede estar vacío");
        }

        if (usuario.getPassword().length() < 6) {
            throw new IllegalArgumentException("La contraseña es muy corta");
        }

        if (usuario.getUsername().matches(".*[áéíóúÁÉÍÓÚñÑ].*")) {
            throw new IllegalArgumentException("El usuario no puede contener tildes o ñ");
        }

        return usuarioDAO.guardar(usuario);
    }

    // ELIMINAR
    public boolean eliminarUsuario(Long id) {
        return usuarioDAO.eliminar(id);
    }

    // LISTAR (la necesitamos para la JTable)
    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }
}
