package ec.edu.sistemalicencias.view;

import ec.edu.sistemalicencias.controller.AuthController;
import ec.edu.sistemalicencias.model.entities.Usuario;
import ec.edu.sistemalicencias.model.exceptions.BaseDatosException;

import javax.swing.*;

public class LoginView extends JFrame {

    private JPanel mainPanel;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    private AuthController authController;

    public LoginView() {
        authController = new AuthController();
        setContentPane(mainPanel);
        setTitle("Login - Sistema de Licencias");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        btnLogin.addActionListener(e -> autenticar());
    }

    private void autenticar() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese usuario y contraseña",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Usuario u = authController.login(usuario, password);

            if (u != null) {
                JOptionPane.showMessageDialog(this,
                        "Bienvenido " + u.getRol(),
                        "Acceso correcto",
                        JOptionPane.INFORMATION_MESSAGE);

                // Redirección por rol
                if ("ADMIN".equals(u.getRol())) {
                    // new UsuarioView(u).setVisible(true);
                } else {
                    // new UsuarioViewAnalista(u).setVisible(true);
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Credenciales incorrectas",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (BaseDatosException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}


