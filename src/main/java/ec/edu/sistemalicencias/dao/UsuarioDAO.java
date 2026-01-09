package ec.edu.sistemalicencias.dao;

import ec.edu.sistemalicencias.model.entities.Usuario;
import java.util.List;

public interface UsuarioDAO {

    Usuario login(String usuario, String contrasena);

    boolean crear(Usuario usuario);

    boolean actualizar(Usuario usuario);

    boolean eliminar(long id);

    Usuario buscarPorId(long id);

    List<Usuario> listar();
}
