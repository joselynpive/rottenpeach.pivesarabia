/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.vista;
import com.rottenpeach.modelo.Pelicula;
import com.rottenpeach.persistencia.GestorArchivos;
import com.rottenpeach.persistencia.GestorPeliculasRAF;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 *Ventana principal de Rotten Peach.
 * @author Alex Pyve
 */
public class FrmPrincipal extends JFrame{
        /** Gestor de películas del archivo RAF. */
    private final GestorPeliculasRAF gestorPeliculas;

    /** Modelo no editable que alimenta la tabla. */
    private final DefaultTableModel modeloTabla;

    /** Tabla visible del catálogo. */
    private final JTable tablaPeliculas;

    /** Campo para filtrar el catálogo. */
    private final JTextField campoBusqueda;

    /** Etiqueta de estado de la ventana. */
    private final JLabel etiquetaEstado;

    /**
     * Crea e inicializa la ventana principal.
     *
     * @throws IOException si no se pueden preparar las carpetas o leer
     *         peliculas.dat
     */
    public FrmPrincipal() throws IOException {
        super("Rotten Peach");

        GestorArchivos gestorArchivos =
                new GestorArchivos(new File("RottenPeachData"));
        gestorPeliculas = new GestorPeliculasRAF(
                new File(gestorArchivos.getCarpetaRaiz(), "peliculas.dat")
        );

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID", "Título", "Director", "Año", "Género",
                    "Duraznos", "Vista", "Favorita"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaPeliculas = new JTable(modeloTabla);
        campoBusqueda = new JTextField(25);
        etiquetaEstado = new JLabel("Listo");

        crearInterfaz();
        cargarTabla();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(760, 480));
        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    /**
     * Construye los paneles y conecta los eventos de la ventana.
     */
    private void crearInterfaz() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(8, 8));

        JPanel panelSuperior = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        JLabel titulo = new JLabel("Rotten Peach");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));

        JLabel etiquetaBusqueda = new JLabel("Buscar:");
        JButton botonRecargar = new JButton("Recargar");

        panelSuperior.add(titulo);
        panelSuperior.add(etiquetaBusqueda);
        panelSuperior.add(campoBusqueda);
        panelSuperior.add(botonRecargar);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(
                new JScrollPane(tablaPeliculas),
                BorderLayout.CENTER
        );
        panelPrincipal.add(etiquetaEstado, BorderLayout.SOUTH);

        setContentPane(panelPrincipal);

        botonRecargar.addActionListener(evento -> cargarTabla());

        campoBusqueda.getDocument().addDocumentListener(
                new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                cargarTabla();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                cargarTabla();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                cargarTabla();
            }
        });

        tablaPeliculas.getSelectionModel().addListSelectionListener(
                new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent evento) {
                if (!evento.getValueIsAdjusting()) {
                    actualizarEstadoSeleccion();
                }
            }
        });

        tablaPeliculas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (evento.getClickCount() == 2) {
                    actualizarEstadoSeleccion();
                }
            }
        });
    }

    /**
     * Consulta las películas activas y filtra la tabla en tiempo real.
     */
    private void cargarTabla() {
        try {
            modeloTabla.setRowCount(0);

            String filtro = campoBusqueda.getText()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            List<Pelicula> peliculas =
                    gestorPeliculas.listarActivas();

            int coincidencias = 0;

            for (Pelicula pelicula : peliculas) {
                String textoBusqueda = (
                        pelicula.getTitulo() + " "
                        + pelicula.getDirector() + " "
                        + pelicula.getGenero()
                ).toLowerCase(Locale.ROOT);

                if (textoBusqueda.contains(filtro)) {
                    modeloTabla.addRow(new Object[]{
                        pelicula.getId(),
                        pelicula.getTitulo(),
                        pelicula.getDirector(),
                        pelicula.getAnio(),
                        pelicula.getGenero(),
                        pelicula.getCalificacionPromedio(),
                        pelicula.isVista() ? "Sí" : "No",
                        pelicula.isFavorita() ? "Sí" : "No"
                    });
                    coincidencias++;
                }
            }

            etiquetaEstado.setText(
                    "Películas encontradas: " + coincidencias
            );
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo cargar el catálogo: "
                    + excepcion.getMessage()
            );
        }
    }

    /**
     * Actualiza el estado cuando se selecciona una fila.
     */
    private void actualizarEstadoSeleccion() {
        int filaSeleccionada = tablaPeliculas.getSelectedRow();

        if (filaSeleccionada >= 0) {
            Object titulo = modeloTabla.getValueAt(
                    filaSeleccionada,
                    1
            );
            etiquetaEstado.setText(
                    "Película seleccionada: " + titulo
            );
        } else {
            etiquetaEstado.setText("Listo");
        }
    }

    /**
     * Muestra un error en un cuadro de diálogo.
     *
     * @param mensaje texto que se mostrará al usuario
     */
    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Inicia Rotten Peach en el hilo de eventos de Swing.
     *
     * @param argumentos argumentos de línea de comandos
     */
    public static void main(String[] argumentos) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    FrmPrincipal ventana = new FrmPrincipal();
                    ventana.setVisible(true);
                } catch (IOException excepcion) {
                    JOptionPane.showMessageDialog(
                            null,
                            "No se pudo iniciar Rotten Peach: "
                            + excepcion.getMessage(),
                            "Error de inicio",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
    }
}
