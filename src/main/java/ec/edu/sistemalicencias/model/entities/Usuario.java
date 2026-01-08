package ec.edu.sistemalicencias.model.entities;

public class Usuario {

    private Long id;
    private String username;
    private String password;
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
            throw new IllegalArgumentException("El usuario no puede estar vacío");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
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


    public void setContrasena(String contrasena) {
    }

    public void setUsuario(String usuario) {
    }

    public void setNombre(String nombre) {
    }
}
