package controlador;

import modelo.persona;
import modelo.personaDAO;
import vista.ventana;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: Maneja eventos, acciones y sincroniza Vista ↔ Modelo.
 */
public class logica_ventana {

    private final ventana vista;
    private final personaDAO dao;
    private final List<persona> contactos; // lista en memoria
    private persona contactoSeleccionado = null;

    public logica_ventana(ventana vista) {

        this.vista = vista;
        this.dao = new personaDAO();
        this.contactos = new ArrayList<>();

        inicializarEventos();
        cargarDatosIniciales();
    }

    /**
     * Carga datos desde CSV al iniciar la aplicación.
     */
    private void cargarDatosIniciales() {
        try {
            List<persona> lista = dao.cargarContactos();
            contactos.addAll(lista);
            refrescarTabla();
            vista.actualizarEstadisticas(contactos);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudo cargar el archivo CSV.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Conecta todos los eventos de la UI.
     */
    private void inicializarEventos() {

        // Agregar contacto
        vista.btnAgregar.addActionListener(e -> agregarContacto());

        // Editar contacto
        vista.btnEditar.addActionListener(e -> editarContacto());

        // Eliminar contacto
        vista.btnEliminar.addActionListener(e -> eliminarContacto());

        // Exportar CSV
        vista.btnExportar.addActionListener(e -> exportarCSV());

        // Exportar JSON
        vista.btnExportarJSON.addActionListener(e -> exportarJSON());

        // Importar JSON
        vista.btnImportarJSON.addActionListener(e -> importarJSON());

        // Cambio de idioma
        vista.cmbIdioma.addActionListener(e ->
                vista.cambiarIdioma((String) vista.cmbIdioma.getSelectedItem()));

        // Buscar
        vista.txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrarTabla(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrarTabla(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrarTabla(); }
        });

        // Selección en la tabla
        vista.tablaContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarSeleccion();
            }
        });
    }

    /**
     * Agregar contacto nuevo.
     */
    private void agregarContacto() {
        String nombre = vista.txtNombre.getText();
        String tel = vista.txtTelefono.getText();
        String email = vista.txtEmail.getText();
        String cat = vista.cmbCategoria.getSelectedItem().toString();
        boolean fav = vista.chkFavorito.isSelected();

        if (nombre.isEmpty() || tel.isEmpty()) {
            JOptionPane.showMessageDialog(vista,
                    "Nombre y teléfono son obligatorios.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        persona p = new persona(nombre, tel, email, cat, fav);
        contactos.add(p);

        guardarCambiosCSV();
        refrescarTabla();
        vista.actualizarEstadisticas(contactos);
        limpiarCampos();

        JOptionPane.showMessageDialog(vista, "Contacto agregado correctamente.");
    }

    /**
     * Editar contacto.
     */
    private void editarContacto() {
        if (contactoSeleccionado == null) {
            JOptionPane.showMessageDialog(vista,
                    "Debe seleccionar un contacto para editar.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        contactoSeleccionado.setNombre(vista.txtNombre.getText());
        contactoSeleccionado.setTelefono(vista.txtTelefono.getText());
        contactoSeleccionado.setEmail(vista.txtEmail.getText());
        contactoSeleccionado.setCategoria(vista.cmbCategoria.getSelectedItem().toString());
        contactoSeleccionado.setFavorito(vista.chkFavorito.isSelected());

        guardarCambiosCSV();
        refrescarTabla();
        vista.actualizarEstadisticas(contactos);

        JOptionPane.showMessageDialog(vista, "Contacto editado con éxito.");
    }

    /**
 * Exportar lista actual a CSV (Guardar archivo datosContactos.csv).
 */
private void exportarCSV() {
    try {
        dao.guardarContactos(contactos);
        JOptionPane.showMessageDialog(vista,
                "Archivo CSV exportado correctamente.",
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE);
    } catch (IOException e) {
        JOptionPane.showMessageDialog(vista,
                "Error al exportar CSV.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

    /**
     * Eliminar contacto.
     */
    private void eliminarContacto() {
        if (contactoSeleccionado == null) {
            JOptionPane.showMessageDialog(vista,
                    "Seleccione un contacto para eliminar.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int conf = JOptionPane.showConfirmDialog(
                vista,
                "¿Eliminar este contacto?",
                "Confirmación",
                JOptionPane.YES_NO_OPTION
        );

        if (conf == JOptionPane.YES_OPTION) {
            contactos.remove(contactoSeleccionado);
            guardarCambiosCSV();
            refrescarTabla();
            vista.actualizarEstadisticas(contactos);
            limpiarCampos();
            contactoSeleccionado = null;
        }
    }

    /**
     * Guarda la lista actual en CSV.
     */
    private void guardarCambiosCSV() {
        try {
            dao.guardarContactos(contactos);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vista,
                    "Error al guardar en CSV.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Exportar lista actual a JSON.
     */
    private void exportarJSON() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar como archivo JSON");

        if (chooser.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                dao.guardarContactosJson(contactos);
                JOptionPane.showMessageDialog(vista, "Exportado correctamente.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(vista,
                        "Error al exportar JSON.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Importar contactos desde JSON.
     */
    private void importarJSON() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar archivo JSON");

        if (chooser.showOpenDialog(vista) == JFileChooser.APPROVE_OPTION) {

            File jsonFile = chooser.getSelectedFile();

            try {
                List<persona> importados = dao.cargarContactosDesdeJson(jsonFile);

                if (!importados.isEmpty()) {
                    contactos.clear();
                    contactos.addAll(importados);

                    guardarCambiosCSV();
                    refrescarTabla();
                    vista.actualizarEstadisticas(contactos);

                    JOptionPane.showMessageDialog(vista,
                            "Datos importados correctamente.");
                }

            } catch (IOException e) {
                JOptionPane.showMessageDialog(vista,
                        "Error al cargar JSON.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Cargar datos al seleccionar en la tabla.
     */
    private void cargarSeleccion() {
        int fila = vista.tablaContactos.getSelectedRow();
        if (fila == -1) return;

        int modelRow = vista.tablaContactos.convertRowIndexToModel(fila);

        contactoSeleccionado = contactos.get(modelRow);

        vista.txtNombre.setText(contactoSeleccionado.getNombre());
        vista.txtTelefono.setText(contactoSeleccionado.getTelefono());
        vista.txtEmail.setText(contactoSeleccionado.getEmail());
        vista.cmbCategoria.setSelectedItem(contactoSeleccionado.getCategoria());
        vista.chkFavorito.setSelected(contactoSeleccionado.isFavorito());
    }

    /**
     * Actualiza la tabla con la lista actual.
     */
    private void refrescarTabla() {
        DefaultTableModel model = (DefaultTableModel) vista.tablaContactos.getModel();
        model.setRowCount(0);

        for (persona p : contactos) {
            model.addRow(new Object[]{
                    p.getNombre(),
                    p.getTelefono(),
                    p.getEmail(),
                    p.getCategoria(),
                    p.isFavorito()
            });
        }
    }

    /**
     * Filtro dinámico por búsqueda.
     */
    private void filtrarTabla() {
        String criterio = vista.txtBuscar.getText().toLowerCase();
        DefaultTableModel model = (DefaultTableModel) vista.tablaContactos.getModel();
        model.setRowCount(0);

        for (persona p : contactos) {
            if (p.getNombre().toLowerCase().contains(criterio) ||
                p.getTelefono().toLowerCase().contains(criterio) ||
                p.getCategoria().toLowerCase().contains(criterio)) {

                model.addRow(new Object[]{
                        p.getNombre(),
                        p.getTelefono(),
                        p.getEmail(),
                        p.getCategoria(),
                        p.isFavorito()
                });
            }
        }
    }

    /**
     * Limpia los campos de texto.
     */
    private void limpiarCampos() {
        vista.txtNombre.setText("");
        vista.txtTelefono.setText("");
        vista.txtEmail.setText("");
        vista.chkFavorito.setSelected(false);
    }
}