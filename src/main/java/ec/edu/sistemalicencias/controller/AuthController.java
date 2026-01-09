package ec.edu.sistemalicencias.controller;

import ec.edu.sistemalicencias.model.entities.Usuario;
import ec.edu.sistemalicencias.service.UsuarioService;

public class AuthController {

    private UsuarioService usuarioService;

    public AuthController() {
        usuarioService = new UsuarioService();
    }

    public Usuario login(String usuario, String contrasena) {
        return usuarioService.login(usuario, contrasena);
    }
}

