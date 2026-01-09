package ec.edu.sistemalicencias.service;

import ec.edu.sistemalicencias.dao.UsuarioDAO;
import ec.edu.sistemalicencias.dao.impl.UsuarioDAOImpl;
import ec.edu.sistemalicencias.model.entities.Usuario;

import java.util.List;

public class UsuarioService {

    private UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAOImpl();
    }

    // login
    public Usuario login(String usuario, String contrasena) {

        if (usuario == null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no puede estar vacío");
        }

        if (contrasena == null || contrasena.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }

        return usuarioDAO.login(usuario, contrasena);
    }

    // crear
    public boolean crearUsuario(Usuario u) {

        if (u == null) {
            throw new IllegalArgumentException("Usuario inválido");
        }

        // Validación mínima
        if (u.getUsuario().length() < 3) {
            throw new IllegalArgumentException("El nombre de usuario debe tener al menos 3 caracteres");
        }

        // Validación del rol
        if (!u.getRol().equals("ADMIN") && !u.getRol().equals("ANALISTA")) {
            throw new IllegalArgumentException("Rol inválido");
        }

        return usuarioDAO.crear(u);
    }

    // actualizar
    public boolean actualizarUsuario(Usuario u) {

        if (u == null || u.getId() == null) {
            throw new IllegalArgumentException("Usuario inválido");
        }

        return usuarioDAO.actualizar(u);
    }

    // eliminar
    public boolean eliminarUsuario(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }

        return usuarioDAO.eliminar(id);
    }

    // listar
    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listar();
    }

    // buscar por id
    public Usuario buscarPorId(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }

        return usuarioDAO.buscarPorId(id);
    }
}
