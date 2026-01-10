package ec.edu.sistemalicencias.model.entities;

import ec.edu.sistemalicencias.model.exceptions.CredencialesInvalidasException;
import ec.edu.sistemalicencias.model.exceptions.PasswordDebilException;

public class Usuario {

    private Long id;
    private String username;
    private String password;
    private String nombres;
    private String apellidos;
    private String rol; // ADMIN o ANALISTA
    private boolean estado;

    public Usuario() {
        this.estado = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new CredencialesInvalidasException("El usuario no puede estar vacío");
        }
        if (!username.matches("^[a-zA-Z0-9]+$")) {
            throw new CredencialesInvalidasException("El usuario no puede contener tildes ni caracteres especiales");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new CredencialesInvalidasException("La contraseña no puede estar vacía");
        }
        if (password.length() < 8) {
            throw new PasswordDebilException("La contraseña debe tener al menos 8 caracteres");
        }
        this.password = password;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        if (rol == null || (!rol.equals("ADMIN") && !rol.equals("ANALISTA"))) {
            throw new IllegalArgumentException("Rol inválido");
        }
        this.rol = rol;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String getNombres() {
        return nombres;
    }
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }


}
