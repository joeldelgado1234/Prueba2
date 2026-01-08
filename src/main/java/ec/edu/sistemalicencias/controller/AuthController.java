package ec.edu.sistemalicencias.controller;

import ec.edu.sistemalicencias.dao.UsuarioDAO;
import ec.edu.sistemalicencias.model.entities.Usuario;
import ec.edu.sistemalicencias.model.exceptions.BaseDatosException;


public class AuthController {
    private final UsuarioDAO usuarioDAO;

    public AuthController() {
        this.usuarioDAO = new UsuarioDAO();
    }
    public Usuario login(String username, String password) throws BaseDatosException {
        return usuarioDAO.login(username, password);
    }
}
