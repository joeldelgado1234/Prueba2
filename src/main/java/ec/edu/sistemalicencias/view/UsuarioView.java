package ec.edu.sistemalicencias.view;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import ec.edu.sistemalicencias.controller.UsuarioController;
import ec.edu.sistemalicencias.model.entities.Usuario;
import ec.edu.sistemalicencias.model.exceptions.BaseDatosException;
import ec.edu.sistemalicencias.util.UsuariosPDFGenerator;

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

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        panelCrud = new JPanel();
        panelCrud.setLayout(new GridLayoutManager(8, 5, new Insets(0, 0, 0, 0), -1, -1));
        final JLabel label1 = new JLabel();
        label1.setText("Usuarios del Sistema");
        panelCrud.add(label1, new GridConstraints(0, 0, 1, 5, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnGuardar = new JButton();
        btnGuardar.setText("Guardar");
        panelCrud.add(btnGuardar, new GridConstraints(6, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnLimpiar = new JButton();
        btnLimpiar.setText("Limpiar");
        panelCrud.add(btnLimpiar, new GridConstraints(6, 4, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnEliminar = new JButton();
        btnEliminar.setText("Eliminar");
        panelCrud.add(btnEliminar, new GridConstraints(6, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        chkActivo = new JCheckBox();
        chkActivo.setText("Estado(activo)");
        panelCrud.add(chkActivo, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panelCrud.add(scrollPane1, new GridConstraints(7, 1, 1, 3, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tblUsuarios = new JTable();
        scrollPane1.setViewportView(tblUsuarios);
        btnActualizar = new JButton();
        btnActualizar.setText("Actualizar");
        panelCrud.add(btnActualizar, new GridConstraints(6, 1, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtPassword = new JPasswordField();
        panelCrud.add(txtPassword, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        txtNombres = new JTextField();
        panelCrud.add(txtNombres, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        txtApellidos = new JTextField();
        panelCrud.add(txtApellidos, new GridConstraints(5, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Apellidos:");
        panelCrud.add(label2, new GridConstraints(5, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Nombres: ");
        panelCrud.add(label3, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Password: ");
        panelCrud.add(label4, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        txtUsuario = new JTextField();
        panelCrud.add(txtUsuario, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Usuario: ");
        panelCrud.add(label5, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cmbRol = new JComboBox();
        final DefaultComboBoxModel defaultComboBoxModel1 = new DefaultComboBoxModel();
        defaultComboBoxModel1.addElement("ADMIN");
        defaultComboBoxModel1.addElement("ANALISTA");
        cmbRol.setModel(defaultComboBoxModel1);
        panelCrud.add(cmbRol, new GridConstraints(1, 2, 1, 2, GridConstraints.ANCHOR_EAST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        btnGenerarPDF = new JButton();
        btnGenerarPDF.setText("GenerarPDF");
        panelCrud.add(btnGenerarPDF, new GridConstraints(7, 0, 1, 1, GridConstraints.ANCHOR_SOUTHWEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelCrud;
    }
}
