package com.poli.estudiantes;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.ChangeListener;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * Interfaz gráfica principal de la aplicación EstudiantesPoliApp.
 *
 * Construida con Java Swing. Contiene cuatro pestañas:
 *   1. Cargar CSV   → inserta registros desde un archivo CSV a Firestore
 *   2. Buscar       → consulta y muestra registros de la colección
 *   3. Editar       → modifica campos de un registro existente
 *   4. Eliminar     → elimina un registro con confirmación previa
 *
 * Actividad Sumativa Unidad 4 – Fundamentos de la Tecnología Cloud
 * Politécnico Grancolombiano | Juan Ignacio Silva Laguna | 2026
 */
public class AppGUI extends JFrame {

    // ─── Colores corporativos ─────────────────────────────────────
    private static final Color AZUL_POLI   = new Color(0x1F, 0x4E, 0x79);
    private static final Color AZUL_CLARO  = new Color(0x2E, 0x75, 0xB6);
    private static final Color VERDE       = new Color(0x10, 0x7C, 0x41);
    private static final Color ROJO        = new Color(0xC0, 0x00, 0x00);
    private static final Color GRIS_FONDO  = new Color(0xF4, 0xF6, 0xF9);
    private static final Color BLANCO      = Color.WHITE;
    private static final Font  FONT_TITULO = new Font("Arial", Font.BOLD, 22);
    private static final Font  FONT_LABEL  = new Font("Arial", Font.PLAIN, 13);
    private static final Font  FONT_BOLD   = new Font("Arial", Font.BOLD, 13);

    private final FirestoreManager fm;
    private JTabbedPane tabs;

    // ─── Tabla compartida (Buscar / selección para Editar y Eliminar) ──
    private DefaultTableModel tableModel;
    private JTable tabla;
    private List<Estudiante> listaActual = new ArrayList<>();

    // ─── Panel Cargar CSV ──────────────────────────────────────────
    private JTextField txtRutaCSV;
    private JTextArea  logCSV;

    // ─── Panel Editar ──────────────────────────────────────────────
    private JTextField[] editCampos;   // orden: nombre,apellido,telefono,edad,correo,direccion,universidad,semestre,jornada,sexo
    private JLabel       lblEditID;

    // ─── Panel Eliminar ───────────────────────────────────────────
    private JTextArea infoEliminar;
    private JLabel    lblElimID;

    // ─── Estado: estudiante seleccionado ──────────────────────────
    private Estudiante estudianteSeleccionado;

    // ─── Controles de la pestaña Buscar (accesibles para auto-refresh) ──
    private JTextField txtBuscarTabla;
    private JLabel     lblConteoTabla;

    // =============================================================
    // CONSTRUCTOR
    // =============================================================
    public AppGUI(FirestoreManager fm) {
        this.fm = fm;
        setTitle("EstudiantesPoliApp — Politécnico Grancolombiano");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(GRIS_FONDO);
        setLayout(new BorderLayout());

        add(crearHeader(), BorderLayout.NORTH);
        tabs = crearTabs();
        add(tabs, BorderLayout.CENTER);
        add(crearFooter(), BorderLayout.SOUTH);

        // Auto-refresh tabla Buscar al cambiar a esa pestana
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) refrescarTabla();
        });
    }

    // =============================================================
    // HEADER
    // =============================================================
    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AZUL_POLI);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel titulo = new JLabel("Sistema de Gestión de Estudiantes — Firestore");
        titulo.setFont(FONT_TITULO);
        titulo.setForeground(BLANCO);

        JLabel subtitulo = new JLabel("Fundamentos de la Tecnología Cloud · Unidad 4");
        subtitulo.setFont(new Font("Arial", Font.ITALIC, 12));
        subtitulo.setForeground(new Color(0xBD, 0xD7, 0xEE));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);
        header.add(textos, BorderLayout.CENTER);
        return header;
    }

    // =============================================================
    // FOOTER
    // =============================================================
    private JPanel crearFooter() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        f.setBackground(AZUL_POLI);
        f.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        JLabel lbl = new JLabel("Juan Ignacio Silva Laguna · 2026 · Proyecto: EstudiantesPoli");
        lbl.setFont(new Font("Arial", Font.PLAIN, 11));
        lbl.setForeground(new Color(0xBD, 0xD7, 0xEE));
        f.add(lbl);
        return f;
    }

    // =============================================================
    // PESTAÑAS
    // =============================================================
    private JTabbedPane crearTabs() {
        JTabbedPane tp = new JTabbedPane(JTabbedPane.TOP);
        tp.setFont(FONT_BOLD);
        tp.setBackground(GRIS_FONDO);

        tp.addTab("Cargar CSV",  crearTabCargar());
        tp.addTab("Buscar",       crearTabBuscar());
        tp.addTab("Editar",       crearTabEditar());
        tp.addTab("Eliminar",     crearTabEliminar());
        return tp;
    }

    // ─────────────────────────────────────────────────────────────
    // TAB 1 — CARGAR CSV
    // ─────────────────────────────────────────────────────────────
    private JPanel crearTabCargar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(GRIS_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // --- Selección de archivo ---
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        txtRutaCSV = new JTextField();
        txtRutaCSV.setFont(FONT_LABEL);
        txtRutaCSV.setEditable(false);
        txtRutaCSV.setText("estudiantes.csv");

        JButton btnExaminar = boton("Examinar…", AZUL_CLARO);
        btnExaminar.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV", "csv"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                txtRutaCSV.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        JButton btnCargar = boton("Cargar a Firestore", VERDE);
        btnCargar.addActionListener(e -> ejecutarCargarCSV());

        fila.add(new JLabel("Archivo CSV:  "), BorderLayout.WEST);
        fila.add(txtRutaCSV, BorderLayout.CENTER);

        JPanel botonesCSV = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesCSV.setOpaque(false);
        botonesCSV.add(btnExaminar);
        botonesCSV.add(btnCargar);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(seccionTitulo("1. Seleccionar y cargar archivo CSV"), BorderLayout.NORTH);
        top.add(fila, BorderLayout.CENTER);
        top.add(botonesCSV, BorderLayout.SOUTH);

        // --- Log de resultados ---
        logCSV = new JTextArea();
        logCSV.setFont(new Font("Courier New", Font.PLAIN, 12));
        logCSV.setEditable(false);
        logCSV.setBackground(new Color(0x1E, 0x1E, 0x1E));
        logCSV.setForeground(new Color(0xD4, 0xD4, 0xD4));
        logCSV.setMargin(new Insets(10, 12, 10, 12));
        logCSV.setText("— Aquí aparecerán los resultados de la carga —\n");

        JScrollPane scroll = new JScrollPane(logCSV);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AZUL_CLARO),
            "Log de carga", TitledBorder.LEFT, TitledBorder.TOP,
            FONT_BOLD, AZUL_CLARO));

        p.add(top, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void ejecutarCargarCSV() {
        String ruta = txtRutaCSV.getText().trim();
        logCSV.setText("");
        log("Leyendo archivo: " + ruta + "\n");

        new SwingWorker<Void, String>() {
            @Override protected Void doInBackground() throws Exception {
                List<Estudiante> lista = LectorCSV.leerEstudiantes(ruta);
                publish("Se leyeron " + lista.size() + " registros del CSV.\n");
                if (lista.isEmpty()) { publish("El archivo no contiene datos.\n"); return null; }

                int ok = 0;
                for (Estudiante e : lista) {
                    String id = fm.insertarEstudiante(e);
                    ok++;
                    publish(ok + ". [" + id.substring(0, 8) + "...] " + e.getNombre() + " " + e.getApellido());
                }
                publish("\nCarga completada. " + ok + " registro(s) insertado(s) en Firestore.");
                return null;
            }
            @Override protected void process(List<String> chunks) {
                chunks.forEach(s -> log(s + "\n"));
            }
            @Override protected void done() {
                try { get(); }
                catch (Exception ex) { log("\nError: " + ex.getCause().getMessage()); }
            }
        }.execute();
    }

    // ─────────────────────────────────────────────────────────────
    // TAB 2 — BUSCAR
    // ─────────────────────────────────────────────────────────────
    private JPanel crearTabBuscar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(GRIS_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // --- Barra de búsqueda ---
        txtBuscarTabla = new JTextField();
        txtBuscarTabla.setFont(FONT_LABEL);
        txtBuscarTabla.putClientProperty("JTextField.placeholderText", "nombre, apellido o correo...");

        JButton btnBuscar = boton("Buscar", AZUL_CLARO);
        JButton btnTodos  = boton("Mostrar todos", AZUL_POLI);

        JPanel barraB = new JPanel(new BorderLayout(8, 0));
        barraB.setOpaque(false);
        barraB.add(new JLabel("Buscar:  "), BorderLayout.WEST);
        barraB.add(txtBuscarTabla, BorderLayout.CENTER);
        JPanel btnsB = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnsB.setOpaque(false);
        btnsB.add(btnBuscar);
        btnsB.add(btnTodos);
        barraB.add(btnsB, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(seccionTitulo("2. Consultar estudiantes"), BorderLayout.NORTH);
        top.add(barraB, BorderLayout.CENTER);

        // --- Tabla de resultados ---
        String[] cols = {"ID Documento","Nombre","Apellido","Teléfono","Edad","Correo","Dirección","Universidad","Semestre","Jornada","Sexo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(tableModel);
        tabla.setFont(FONT_LABEL);
        tabla.setRowHeight(26);
        tabla.setSelectionBackground(new Color(0xBD, 0xD7, 0xEE));
        tabla.setGridColor(new Color(0xDD, 0xDD, 0xDD));
        tabla.getTableHeader().setFont(FONT_BOLD);
        tabla.getTableHeader().setBackground(AZUL_POLI);
        tabla.getTableHeader().setForeground(BLANCO);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(200);
        for (int i = 1; i < cols.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(120);

        // Al seleccionar fila → actualizar estudianteSeleccionado
        tabla.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                estudianteSeleccionado = listaActual.get(tabla.getSelectedRow());
                cargarDatosEnEditor(estudianteSeleccionado);
                cargarDatosEnEliminador(estudianteSeleccionado);
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(AZUL_CLARO));
        scrollTabla.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        lblConteoTabla = new JLabel(" 0 resultados");
        lblConteoTabla.setFont(new Font("Arial", Font.ITALIC, 12));
        lblConteoTabla.setForeground(Color.GRAY);

        // Acciones
        ActionListener accionBuscar = e -> {
            String q = txtBuscarTabla.getText().trim();
            new SwingWorker<List<Estudiante>, Void>() {
                @Override protected List<Estudiante> doInBackground() throws Exception {
                    return fm.buscarPorTexto(q);
                }
                @Override protected void done() {
                    try {
                        listaActual = get();
                        llenarTabla(listaActual);
                        lblConteoTabla.setText("  " + listaActual.size() + " resultado(s)");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(AppGUI.this, "Error: " + ex.getCause().getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        };

        btnBuscar.addActionListener(accionBuscar);
        txtBuscarTabla.addActionListener(accionBuscar);
        btnTodos.addActionListener(e -> { txtBuscarTabla.setText(""); accionBuscar.actionPerformed(e); });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(lblConteoTabla, BorderLayout.WEST);
        JLabel hint = new JLabel("  Seleccione una fila para editar o eliminar en las otras pestanas  ");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        bottom.add(hint, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(scrollTabla, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void llenarTabla(List<Estudiante> lista) {
        tableModel.setRowCount(0);
        for (Estudiante e : lista) {
            tableModel.addRow(new Object[]{
                e.getId(), e.getNombre(), e.getApellido(),
                e.getTelefono(), e.getEdad(), e.getCorreo(),
                e.getDireccion(), e.getUniversidad(), e.getSemestre(),
                e.getJornada(), e.getSexo()
            });
        }
    }

    // ─────────────────────────────────────────────────────────────
    // TAB 3 — EDITAR
    // ─────────────────────────────────────────────────────────────
    private JPanel crearTabEditar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(GRIS_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(seccionTitulo("3. Editar estudiante"), BorderLayout.NORTH);
        JLabel hint = new JLabel("  Primero busque y seleccione un registro en la pestana Buscar");
        hint.setFont(new Font("Arial", Font.ITALIC, 12));
        hint.setForeground(AZUL_CLARO);
        top.add(hint, BorderLayout.CENTER);

        // Formulario
        String[] labels = {"Nombre","Apellido","Teléfono","Edad","Correo","Dirección","Universidad","Semestre","Jornada","Sexo"};
        editCampos = new JTextField[labels.length];

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BLANCO);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCC, 0xCC, 0xCC)),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 8, 5, 8);
        gc.anchor = GridBagConstraints.WEST;

        // ID (solo lectura)
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(lbl("ID Documento:"), gc);
        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        lblEditID = new JLabel("— seleccione un registro —");
        lblEditID.setFont(new Font("Courier New", Font.BOLD, 12));
        lblEditID.setForeground(Color.GRAY);
        form.add(lblEditID, gc);

        // Campos editables (2 columnas)
        for (int i = 0; i < labels.length; i++) {
            int col = (i % 2) * 2;
            int row = 1 + (i / 2);
            gc.gridx = col; gc.gridy = row; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
            form.add(lbl(labels[i] + ":"), gc);
            editCampos[i] = new JTextField(18);
            editCampos[i].setFont(FONT_LABEL);
            gc.gridx = col + 1; gc.gridy = row; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
            form.add(editCampos[i], gc);
        }

        // Botón guardar
        JButton btnGuardar = boton("Guardar cambios", VERDE);
        btnGuardar.addActionListener(e -> ejecutarEditar());
        gc.gridx = 0; gc.gridy = 1 + (labels.length / 2) + 1;
        gc.gridwidth = 4; gc.anchor = GridBagConstraints.CENTER; gc.fill = GridBagConstraints.NONE;
        form.add(btnGuardar, gc);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(form), BorderLayout.CENTER);
        return p;
    }

    private void cargarDatosEnEditor(Estudiante e) {
        lblEditID.setText(e.getId());
        lblEditID.setForeground(AZUL_POLI);
        String[] vals = {e.getNombre(), e.getApellido(), e.getTelefono(),
                         String.valueOf(e.getEdad()), e.getCorreo(), e.getDireccion(),
                         e.getUniversidad(), String.valueOf(e.getSemestre()),
                         e.getJornada(), e.getSexo()};
        for (int i = 0; i < editCampos.length; i++) editCampos[i].setText(vals[i]);
    }

    private void ejecutarEditar() {
        if (estudianteSeleccionado == null) {
            JOptionPane.showMessageDialog(this,
                "Primero seleccione un registro en la pestana Buscar.",
                "Sin seleccion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Map<String, Object> campos = new LinkedHashMap<>();
        String[] keys = {"nombre","apellido","telefono","edad","correo","direccion","universidad","semestre","jornada","sexo"};
        for (int i = 0; i < keys.length; i++) {
            String val = editCampos[i].getText().trim();
            if (val.isEmpty()) continue;
            if (keys[i].equals("edad") || keys[i].equals("semestre")) {
                try { campos.put(keys[i], Long.parseLong(val)); }
                catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                        "El campo '" + keys[i] + "' debe ser numérico.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else { campos.put(keys[i], val); }
        }

        if (campos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay cambios para guardar.", "Sin cambios", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String id = estudianteSeleccionado.getId();
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                fm.editarEstudiante(id, campos);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(AppGUI.this,
                        "Estudiante actualizado correctamente.\nCampos modificados: " + campos.keySet(),
                        "Exito", JOptionPane.INFORMATION_MESSAGE);
                    estudianteSeleccionado = null;
                    lblEditID.setText("— seleccione un registro —");
                    lblEditID.setForeground(Color.GRAY);
                    for (JTextField tf : editCampos) tf.setText("");
                    refrescarTabla();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AppGUI.this,
                        "Error al editar: " + ex.getCause().getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // ─────────────────────────────────────────────────────────────
    // TAB 4 — ELIMINAR
    // ─────────────────────────────────────────────────────────────
    private JPanel crearTabEliminar() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(GRIS_FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(seccionTitulo("4. Eliminar estudiante"), BorderLayout.NORTH);
        JLabel hint = new JLabel("  Primero busque y seleccione un registro en la pestana Buscar");
        hint.setFont(new Font("Arial", Font.ITALIC, 12));
        hint.setForeground(ROJO);
        top.add(hint, BorderLayout.CENTER);

        // Panel de información del registro seleccionado
        infoEliminar = new JTextArea(10, 40);
        infoEliminar.setEditable(false);
        infoEliminar.setFont(new Font("Courier New", Font.PLAIN, 13));
        infoEliminar.setBackground(new Color(0xFF, 0xF3, 0xF3));
        infoEliminar.setForeground(new Color(0x60, 0x00, 0x00));
        infoEliminar.setMargin(new Insets(14, 14, 14, 14));
        infoEliminar.setText("— Ningun registro seleccionado —\n\nSeleccione un estudiante en la pestana Buscar");
        infoEliminar.setBorder(BorderFactory.createLineBorder(ROJO));

        lblElimID = new JLabel();

        JButton btnEliminar = boton("Confirmar eliminacion", ROJO);
        btnEliminar.addActionListener(e -> ejecutarEliminar());

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(new JScrollPane(infoEliminar), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botones.setOpaque(false);
        botones.add(btnEliminar);
        centro.add(botones, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    private void cargarDatosEnEliminador(Estudiante e) {
        lblElimID.setText(e.getId());
        infoEliminar.setText(
            "REGISTRO A ELIMINAR\n" +
            "═══════════════════════════════════════\n" +
            "ID:          " + e.getId()         + "\n" +
            "Nombre:      " + e.getNombre()      + " " + e.getApellido() + "\n" +
            "Teléfono:    " + e.getTelefono()    + "\n" +
            "Edad:        " + e.getEdad()        + "\n" +
            "Correo:      " + e.getCorreo()      + "\n" +
            "Dirección:   " + e.getDireccion()   + "\n" +
            "Universidad: " + e.getUniversidad() + "\n" +
            "Semestre:    " + e.getSemestre()    + "\n" +
            "Jornada:     " + e.getJornada()     + "\n" +
            "Sexo:        " + e.getSexo()        + "\n\n" +
            "ADVERTENCIA: Esta accion es irreversible."
        );
    }

    private void ejecutarEliminar() {
        if (estudianteSeleccionado == null) {
            JOptionPane.showMessageDialog(this,
                "Primero seleccione un registro en la pestana Buscar.",
                "Sin seleccion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea eliminar al estudiante:\n" +
            estudianteSeleccionado.getNombre() + " " + estudianteSeleccionado.getApellido() +
            " (ID: " + estudianteSeleccionado.getId() + ")?\n\nADVERTENCIA: Esta accion no se puede deshacer.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        String id = estudianteSeleccionado.getId();
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                fm.eliminarEstudiante(id);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(AppGUI.this,
                        "Estudiante eliminado correctamente.",
                        "Exito", JOptionPane.INFORMATION_MESSAGE);
                    estudianteSeleccionado = null;
                    infoEliminar.setText("— Ningun registro seleccionado —");
                    refrescarTabla();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AppGUI.this,
                        "Error al eliminar: " + ex.getCause().getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // =============================================================
    // UTILIDADES DE UI
    // =============================================================

    private JLabel seccionTitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Arial", Font.BOLD, 16));
        l.setForeground(AZUL_POLI);
        l.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL_CLARO));
        return l;
    }

    private JLabel lbl(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONT_BOLD);
        return l;
    }

    private JButton boton(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setFont(FONT_BOLD);
        b.setBackground(fondo);
        b.setForeground(BLANCO);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(7, 14, 7, 14));
        b.addMouseListener(new MouseAdapter() {
            final Color original = fondo;
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(original.darker()); }
            @Override public void mouseExited (MouseEvent e) { b.setBackground(original); }
        });
        return b;
    }

    private void refrescarTabla() {
        String q = (txtBuscarTabla != null) ? txtBuscarTabla.getText().trim() : "";
        new SwingWorker<List<Estudiante>, Void>() {
            @Override protected List<Estudiante> doInBackground() throws Exception {
                return fm.buscarPorTexto(q);
            }
            @Override protected void done() {
                try {
                    listaActual = get();
                    llenarTabla(listaActual);
                    if (lblConteoTabla != null)
                        lblConteoTabla.setText("  " + listaActual.size() + " resultado(s)");
                } catch (Exception ex) { /* ignorar errores silenciosos de refresh */ }
            }
        }.execute();
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            logCSV.append(msg);
            logCSV.setCaretPosition(logCSV.getDocument().getLength());
        });
    }
}
