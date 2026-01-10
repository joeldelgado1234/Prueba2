package ec.edu.sistemalicencias.view;

import ec.edu.sistemalicencias.controller.UsuarioController;
import ec.edu.sistemalicencias.model.entities.Usuario;
import ec.edu.sistemalicencias.model.exceptions.BaseDatosException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class UsuarioView extends JFrame {

    // ===== COMPONENTES DEL FORM (.form) =====
    private JPanel panelCrud;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JComboBox<String> cmbRol;
    private JCheckBox chkActivo;
    private JTable tblUsuarios;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnGenerarPDF;

    // ===== CONTROLLER =====
    private UsuarioController usuarioController;
    private DefaultTableModel tableModel;

    public UsuarioView() {
        usuarioController = new UsuarioController();

        setTitle("Gestión de Usuarios");
        setContentPane(panelCrud);
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        inicializarTabla();
        cargarUsuarios();
        configurarEventos();

    }




    // ================= TABLA =================
    private void inicializarTabla() {
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Usuario", "Nombres", "Apellidos", "Rol", "Activo"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblUsuarios.setModel(tableModel);
    }

    private void cargarUsuarios() {
        tableModel.setRowCount(0);
        List<Usuario> lista = usuarioController.listarUsuarios();

        for (Usuario u : lista) {
            tableModel.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getNombres(),
                    u.getApellidos(),
                    u.getRol(),
                    u.isEstado() ? "Sí" : "No"
            });
        }
    }

    private void generarPDFUsuarios() {

        try {
            UsuarioController controller = new UsuarioController();
            List<Usuario> usuarios = controller.listarUsuarios();

            if (usuarios.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No existen usuarios registrados",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("reporte_usuarios.pdf"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

                String ruta = chooser.getSelectedFile().getAbsolutePath();
                if (!ruta.endsWith(".pdf")) ruta += ".pdf";

                UsuariosPDFGenerator.generarReporteUsuarios(usuarios, ruta);

                JOptionPane.showMessageDialog(this,
                        "Reporte PDF generado correctamente",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);

                Desktop.getDesktop().open(new File(ruta));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al generar reporte: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }


    // ================= EVENTOS =================
    private void configurarEventos() {

        btnGenerarPDF.addActionListener(e -> generarPDFUsuarios());

        btnGuardar.addActionListener(e -> guardarUsuario());

        btnActualizar.addActionListener(e -> actualizarUsuario());

        btnEliminar.addActionListener(e -> eliminarUsuario());

        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tblUsuarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarFormularioDesdeTabla();
            }
        });
    }

    // ================= CRUD =================
    private void guardarUsuario() {
        try {
            Usuario u = obtenerUsuarioFormulario();
            usuarioController.guardarUsuario(u);
            JOptionPane.showMessageDialog(this, "Usuario guardado correctamente");
            cargarUsuarios();
            limpiarFormulario();
        } catch (BaseDatosException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void actualizarUsuario() {
        int fila = tblUsuarios.getSelectedRow();
        if (fila == -1) {
            mostrarError("Seleccione un usuario de la tabla");
            return;
        }

        try {
            Usuario u = obtenerUsuarioFormulario();
            u.setId((Long) tableModel.getValueAt(fila, 0));
            usuarioController.guardarUsuario(u);
            JOptionPane.showMessageDialog(this, "Usuario actualizado");
            cargarUsuarios();
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminarUsuario() {
        int fila = tblUsuarios.getSelectedRow();
        if (fila == -1) {
            mostrarError("Seleccione un usuario");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar usuario?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            Long id = (Long) tableModel.getValueAt(fila, 0);
            usuarioController.eliminarUsuario(id);
            cargarUsuarios();
            limpiarFormulario();
        }
    }

    // ================= FORM =================
    private Usuario obtenerUsuarioFormulario() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String rol = (String) cmbRol.getSelectedItem();
        boolean activo = chkActivo.isSelected();

        if (usuario.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Usuario y contraseña son obligatorios");
        }

        Usuario u = new Usuario();
        u.setUsername(usuario);
        u.setPassword(password);
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setRol(rol);
        u.setEstado(activo);

        return u;
    }

    private void cargarFormularioDesdeTabla() {
        int fila = tblUsuarios.getSelectedRow();
        if (fila == -1) return;

        txtUsuario.setText((String) tableModel.getValueAt(fila, 1));
        txtNombres.setText((String) tableModel.getValueAt(fila, 2));
        txtApellidos.setText((String) tableModel.getValueAt(fila, 3));
        cmbRol.setSelectedItem(tableModel.getValueAt(fila, 4));
        chkActivo.setSelected("Sí".equals(tableModel.getValueAt(fila, 5)));
    }

    private void limpiarFormulario() {
        txtUsuario.setText("");
        txtPassword.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        chkActivo.setSelected(true);
        cmbRol.setSelectedIndex(0);
        tblUsuarios.clearSelection();
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

}
