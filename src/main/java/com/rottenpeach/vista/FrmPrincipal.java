/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rottenpeach.vista;

import com.rottenpeach.hilos.TareaImportacionMasiva;
import com.rottenpeach.modelo.Pelicula;
import com.rottenpeach.modelo.Resena;
import com.rottenpeach.persistencia.GestorArchivos;
import com.rottenpeach.persistencia.GestorCatalogoCSV;
import com.rottenpeach.persistencia.GestorPeliculasRAF;
import com.rottenpeach.persistencia.GestorResenasRAF;
import com.rottenpeach.validacion.ValidadorRegex;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;


/**
 *Ventana principal de Rotten Peach.
 * @author Alex Pyve
 */
public class FrmPrincipal extends JFrame{

   
    private static final Color COLOR_FONDO = new Color(18, 19, 23);
    private static final Color COLOR_PANEL = new Color(29, 30, 36);
    private static final Color COLOR_PANEL_CLARO = new Color(38, 39, 46);
    private static final Color COLOR_TEXTO = new Color(242, 237, 239);
    private static final Color COLOR_SECUNDARIO = new Color(157, 153, 161);
    private static final Color COLOR_ACENTO = new Color(238, 143, 183);
    private static final Color COLOR_ESTRELLA = new Color(81, 211, 139);

    private final GestorPeliculasRAF gestorPeliculas;
    private final GestorResenasRAF gestorResenas;
    private final GestorCatalogoCSV gestorCatalogoCSV;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaPeliculas;
    private final JPanel panelGaleria;
    private final JTextField campoBusqueda;
    private final JLabel etiquetaEstado;
    private final JProgressBar barraProgreso;
    private final JLabel etiquetaTituloVista;

    private String vistaActual;
    private Pelicula peliculaSeleccionada;

    private JButton botonMarcarVista;
    private JButton botonCambiarFavorita;
    private JButton botonNuevaResena;
    private JButton botonVerResenas;
    private JButton botonAbrirTrailer;
    private JLabel etiquetaSeleccion;

    public FrmPrincipal() throws IOException {
        super("Rotten Peach");

        GestorArchivos gestorArchivos =
                new GestorArchivos(new File("RottenPeachData"));
        File carpetaDatos = gestorArchivos.getCarpetaRaiz();

        gestorPeliculas = new GestorPeliculasRAF(
                new File(carpetaDatos, "peliculas.dat")
        );
        gestorResenas = new GestorResenasRAF(
                new File(carpetaDatos, "resenas.dat")
        );
        gestorCatalogoCSV = new GestorCatalogoCSV();

        vistaActual = "Catálogo";
        campoBusqueda = new JTextField(24);
        etiquetaEstado = new JLabel("Listo");
        etiquetaTituloVista = new JLabel("Tu catálogo");
        barraProgreso = new JProgressBar();
        panelGaleria = new JPanel(new GridLayout(0, 4, 16, 18));

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID", "Título", "Director", "Año",
                    "Género", "Duraznos", "Vista", "Favorita"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaPeliculas = new JTable(modeloTabla);

        configurarEstilo();
        crearInterfaz();
        cargarCatalogo();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 620));
        setSize(1180, 780);
        setLocationRelativeTo(null);
    }

    private void configurarEstilo() {
        getContentPane().setBackground(COLOR_FONDO);

        tablaPeliculas.setBackground(COLOR_PANEL);
        tablaPeliculas.setForeground(COLOR_TEXTO);
        tablaPeliculas.setGridColor(COLOR_PANEL_CLARO);
        tablaPeliculas.setSelectionBackground(new Color(79, 48, 64));
        tablaPeliculas.setSelectionForeground(COLOR_TEXTO);
        tablaPeliculas.setRowHeight(28);
        tablaPeliculas.getTableHeader().setBackground(COLOR_PANEL_CLARO);
        tablaPeliculas.getTableHeader().setForeground(COLOR_TEXTO);
        tablaPeliculas.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        campoBusqueda.setBackground(COLOR_PANEL_CLARO);
        campoBusqueda.setForeground(COLOR_TEXTO);
        campoBusqueda.setCaretColor(COLOR_ACENTO);
        campoBusqueda.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(66, 67, 75)
                        ),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                )
        );

        panelGaleria.setBackground(COLOR_FONDO);
    }

    private void crearInterfaz() {
        setJMenuBar(crearBarraMenu());

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(COLOR_FONDO);
        raiz.add(crearBarraLateral(), BorderLayout.WEST);
        raiz.add(crearContenido(), BorderLayout.CENTER);
        setContentPane(raiz);

        campoBusqueda.getDocument().addDocumentListener(
                new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                cargarCatalogo();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                cargarCatalogo();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                cargarCatalogo();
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
                    abrirTrailerDeFilaSeleccionada();
                }
            }
        });
    }

    private JPanel crearBarraLateral() {
        JPanel barra = new JPanel();
        barra.setBackground(COLOR_PANEL);
        barra.setPreferredSize(new Dimension(190, 0));
        barra.setBorder(
                BorderFactory.createEmptyBorder(22, 13, 16, 13)
        );
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));

        JLabel marca = new JLabel("Rotten Peach");
        marca.setForeground(COLOR_TEXTO);
        marca.setFont(new Font("SansSerif", Font.BOLD, 21));

        JLabel subtitulo = new JLabel("TU DIARIO DE CINE");
        subtitulo.setForeground(COLOR_ACENTO);
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 9));

        barra.add(marca);
        barra.add(Box.createVerticalStrut(4));
        barra.add(subtitulo);
        barra.add(Box.createVerticalStrut(28));

        agregarBotonNavegacion(barra, "Descubrir");
        agregarBotonNavegacion(barra, "Catálogo");
        agregarBotonNavegacion(barra, "Diario");
        agregarBotonNavegacion(barra, "Reseñas");
        agregarBotonNavegacion(barra, "Por ver");
        agregarBotonNavegacion(barra, "Favoritas");

        barra.add(Box.createVerticalGlue());

        JLabel notaLocal = new JLabel("Datos guardados en este equipo");
        notaLocal.setForeground(COLOR_SECUNDARIO);
        notaLocal.setFont(new Font("SansSerif", Font.PLAIN, 10));
        barra.add(notaLocal);

        return barra;
    }

    private void agregarBotonNavegacion(
            JPanel barra,
            final String nombre
    ) {
        JButton boton = new JButton(nombre);
        boton.setAlignmentX(LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setForeground(
                nombre.equals(vistaActual) ? COLOR_ACENTO : COLOR_TEXTO
        );
        boton.setBackground(COLOR_PANEL);
        boton.setFocusPainted(false);
        boton.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 5)
        );
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addActionListener(evento -> cambiarVista(nombre));

        barra.add(boton);
        barra.add(Box.createVerticalStrut(4));
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBackground(COLOR_FONDO);
        contenido.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 16, 25)
        );

        JPanel encabezado = new JPanel(new BorderLayout(10, 10));
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        etiquetaTituloVista.setForeground(COLOR_TEXTO);
        etiquetaTituloVista.setFont(
                new Font("SansSerif", Font.BOLD, 27)
        );

        JLabel descripcion = new JLabel(
                "Registra lo que ves. Guarda lo que te mueve."
        );
        descripcion.setForeground(COLOR_SECUNDARIO);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 12));

        textos.add(etiquetaTituloVista);
        textos.add(Box.createVerticalStrut(4));
        textos.add(descripcion);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        busqueda.setOpaque(false);

        JLabel buscar = new JLabel("Buscar");
        buscar.setForeground(COLOR_SECUNDARIO);
        busqueda.add(buscar);
        busqueda.add(campoBusqueda);

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(busqueda, BorderLayout.EAST);

        JPanel resumen = crearPanelResumen();
        JPanel parteSuperior = new JPanel(new BorderLayout(0, 10));
        parteSuperior.setOpaque(false);
        parteSuperior.add(resumen, BorderLayout.NORTH);
        parteSuperior.add(crearPanelAcciones(), BorderLayout.SOUTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(COLOR_FONDO);
        pestanas.setForeground(COLOR_TEXTO);

        JScrollPane scrollGaleria = new JScrollPane(panelGaleria);
        scrollGaleria.getViewport().setBackground(COLOR_FONDO);
        scrollGaleria.setBorder(BorderFactory.createEmptyBorder());
        scrollGaleria.getVerticalScrollBar().setUnitIncrement(18);

        pestanas.addTab("Pósteres", scrollGaleria);
        pestanas.addTab("Tabla", new JScrollPane(tablaPeliculas));

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(parteSuperior, BorderLayout.NORTH);
        centro.add(pestanas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 5));
        pie.setOpaque(false);
        etiquetaEstado.setForeground(COLOR_SECUNDARIO);
        pie.add(etiquetaEstado, BorderLayout.SOUTH);

        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(pie, BorderLayout.SOUTH);

        return contenido;
    }

    private JPanel crearPanelAcciones() {
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        acciones.setOpaque(false);

        etiquetaSeleccion = new JLabel("Selecciona una película");
        etiquetaSeleccion.setForeground(COLOR_SECUNDARIO);
        acciones.add(etiquetaSeleccion);

        botonMarcarVista = crearBotonAccion("Marcar como vista");
        botonCambiarFavorita = crearBotonAccion("Añadir a favoritas");
        botonNuevaResena = crearBotonAccion("Registrar reseña");
        botonVerResenas = crearBotonAccion("Ver reseñas");
        botonAbrirTrailer = crearBotonAccion("Ver tráiler");

        botonMarcarVista.addActionListener(evento -> cambiarEstadoVista());
        botonCambiarFavorita.addActionListener(
                evento -> cambiarEstadoFavorita()
        );
        botonNuevaResena.addActionListener(evento -> escribirResena());
        botonVerResenas.addActionListener(evento -> verResenas());
        botonAbrirTrailer.addActionListener(
                evento -> abrirTrailer(peliculaSeleccionada)
        );

        botonMarcarVista.setEnabled(false);
        botonCambiarFavorita.setEnabled(false);
        botonNuevaResena.setEnabled(false);
        botonVerResenas.setEnabled(false);
        botonAbrirTrailer.setEnabled(false);

        acciones.add(botonMarcarVista);
        acciones.add(botonCambiarFavorita);
        acciones.add(botonNuevaResena);
        acciones.add(botonVerResenas);
        acciones.add(botonAbrirTrailer);

        return acciones;
    }

    private JButton crearBotonAccion(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_PANEL_CLARO);
        boton.setForeground(COLOR_TEXTO);
        boton.setFocusPainted(false);
        boton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(66, 67, 75)
                        ),
                        BorderFactory.createEmptyBorder(6, 9, 6, 9)
                )
        );
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JPanel crearPanelResumen() {
        JPanel resumen = new JPanel(new GridLayout(1, 3, 10, 0));
        resumen.setOpaque(false);
        resumen.setPreferredSize(new Dimension(100, 68));

        resumen.add(crearTarjetaResumen("PELÍCULAS", "0"));
        resumen.add(crearTarjetaResumen("VISTAS", "0"));
        resumen.add(crearTarjetaResumen("FAVORITAS", "0"));

        return resumen;
    }

    private JPanel crearTarjetaResumen(String titulo, String valor) {
        JPanel tarjeta = new JPanel(new BorderLayout(6, 3));
        tarjeta.setBackground(COLOR_PANEL);
        tarjeta.setBorder(
                BorderFactory.createEmptyBorder(10, 13, 10, 13)
        );

        JLabel textoTitulo = new JLabel(titulo);
        textoTitulo.setForeground(COLOR_SECUNDARIO);
        textoTitulo.setFont(new Font("SansSerif", Font.BOLD, 9));

        JLabel textoValor = new JLabel(valor);
        textoValor.setName("resumen-" + titulo);
        textoValor.setForeground(COLOR_TEXTO);
        textoValor.setFont(new Font("SansSerif", Font.BOLD, 20));

        tarjeta.add(textoTitulo, BorderLayout.NORTH);
        tarjeta.add(textoValor, BorderLayout.CENTER);
        return tarjeta;
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar barra = new JMenuBar();
        JMenu archivo = new JMenu("Archivo");

        JMenuItem importar = new JMenuItem("Importar catálogo CSV");
        importar.addActionListener(evento -> importarCatalogo());

        JMenuItem exportar = new JMenuItem("Exportar reporte");
        exportar.addActionListener(evento -> exportarReporte());

        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(evento -> dispose());

        archivo.add(importar);
        archivo.add(exportar);
        archivo.addSeparator();
        archivo.add(salir);
        barra.add(archivo);

        return barra;
    }

    private void cambiarVista(String nombre) {
        vistaActual = nombre;
        etiquetaTituloVista.setText(
                nombre.equals("Catálogo") ? "Tu catálogo" : nombre
        );
        cargarCatalogo();
    }

    private void cargarCatalogo() {
        try {
            List<Pelicula> todas = gestorPeliculas.listarActivas();
            List<Pelicula> visibles = new ArrayList<Pelicula>();

            String filtro = campoBusqueda.getText()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            for (Pelicula pelicula : todas) {
                if (coincideConVista(pelicula)
                        && coincideConBusqueda(pelicula, filtro)) {
                    visibles.add(pelicula);
                }
            }

            actualizarTabla(visibles);
            actualizarGaleria(visibles);
            actualizarResumen(todas);

            etiquetaEstado.setText(visibles.size() + " películas");
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo cargar el catálogo: "
                    + excepcion.getMessage()
            );
        }
    }

    private boolean coincideConVista(Pelicula pelicula)
            throws IOException {
        if ("Diario".equals(vistaActual)) {
            return pelicula.isVista();
        }
        if ("Por ver".equals(vistaActual)) {
            return !pelicula.isVista();
        }
        if ("Favoritas".equals(vistaActual)) {
            return pelicula.isFavorita();
        }
        if ("Reseñas".equals(vistaActual)) {
            List<Resena> resenas =
                    gestorResenas.listarActivasPorPelicula(
                            pelicula.getId()
                    );
            return !resenas.isEmpty();
        }
        if ("Descubrir".equals(vistaActual)) {
            return !pelicula.isVista();
        }
        return true;
    }

    private boolean coincideConBusqueda(
            Pelicula pelicula,
            String filtro
    ) {
        if (filtro.isEmpty()) {
            return true;
        }

        String texto = (
                pelicula.getTitulo() + " "
                + pelicula.getDirector() + " "
                + pelicula.getGenero()
        ).toLowerCase(Locale.ROOT);

        return texto.contains(filtro);
    }

    private void actualizarTabla(List<Pelicula> peliculas) {
        modeloTabla.setRowCount(0);

        for (Pelicula pelicula : peliculas) {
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
        }
    }

    private void actualizarGaleria(List<Pelicula> peliculas) {
        panelGaleria.removeAll();

        if (peliculas.isEmpty()) {
            JLabel vacio = new JLabel(
                    "No hay películas en esta sección. "
                    + "Importa catalogo_base.csv desde Archivo.",
                    SwingConstants.CENTER
            );
            vacio.setForeground(COLOR_SECUNDARIO);
            panelGaleria.add(vacio);
        } else {
            for (Pelicula pelicula : peliculas) {
                panelGaleria.add(crearTarjetaPelicula(pelicula));
            }
        }

        panelGaleria.revalidate();
        panelGaleria.repaint();
    }

    private JPanel crearTarjetaPelicula(final Pelicula pelicula) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 7));
        tarjeta.setBackground(COLOR_FONDO);
        tarjeta.setPreferredSize(new Dimension(165, 318));
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel poster = new JLabel(
                "Póster no disponible",
                SwingConstants.CENTER
        );
        poster.setOpaque(true);
        poster.setBackground(COLOR_PANEL_CLARO);
        poster.setForeground(COLOR_SECUNDARIO);
        poster.setFont(new Font("SansSerif", Font.PLAIN, 11));
        poster.setPreferredSize(new Dimension(154, 210));
        poster.setBorder(
                BorderFactory.createLineBorder(new Color(56, 57, 65))
        );

        tarjeta.add(poster, BorderLayout.NORTH);

        JPanel detalles = new JPanel();
        detalles.setOpaque(false);
        detalles.setLayout(new BoxLayout(detalles, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel(
                "<html><b>" + escaparHtml(pelicula.getTitulo())
                + "</b> <span style='color:#999999'>("
                + pelicula.getAnio() + ")</span></html>"
        );
        titulo.setForeground(COLOR_TEXTO);
        titulo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel estrellas = new JLabel(
                crearEstrellas(pelicula.getCalificacionPromedio())
        );
        estrellas.setForeground(COLOR_ESTRELLA);
        estrellas.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel director = new JLabel(pelicula.getDirector());
        director.setForeground(COLOR_SECUNDARIO);
        director.setFont(new Font("SansSerif", Font.PLAIN, 10));

        detalles.add(titulo);
        detalles.add(Box.createVerticalStrut(3));
        detalles.add(estrellas);
        detalles.add(director);
        tarjeta.add(detalles, BorderLayout.CENTER);

        MouseAdapter selectorTarjeta = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                seleccionarPelicula(pelicula);
                if (evento.getClickCount() == 2) {
                    abrirTrailer(pelicula);
                }
            }
        };

        tarjeta.addMouseListener(selectorTarjeta);
        poster.addMouseListener(selectorTarjeta);
        detalles.addMouseListener(selectorTarjeta);
        titulo.addMouseListener(selectorTarjeta);
        estrellas.addMouseListener(selectorTarjeta);
        director.addMouseListener(selectorTarjeta);

        cargarImagenPoster(poster, pelicula.getUrlPoster());
        return tarjeta;
    }

    private void cargarImagenPoster(
            final JLabel etiqueta,
            String direccion
    ) {
        if (direccion == null || direccion.trim().isEmpty()) {
            return;
        }

        String urlImagen = direccion.trim()
                .replace("/w500/", "/w154/");
        final String urlFinal = urlImagen;

        Thread hiloImagen = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL ubicacionPoster;

                    if (urlFinal.startsWith("http://")
                            || urlFinal.startsWith("https://")) {
                        ubicacionPoster = new URL(urlFinal);
                    } else {
                        ubicacionPoster = new File(urlFinal)
                                .toURI()
                                .toURL();
                    }

                    ImageIcon icono = new ImageIcon(ubicacionPoster);

                    if (icono.getIconWidth() > 0) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                etiqueta.setText("");
                                etiqueta.setIcon(icono);
                            }
                        });
                    }
                } catch (Exception excepcion) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            etiqueta.setToolTipText(
                                    "No se pudo cargar el póster."
                            );
                        }
                    });
                }
            }
        }, "RottenPeach-CargaPoster");

        hiloImagen.setDaemon(true);
        hiloImagen.start();
    }

    private String crearEstrellas(double calificacion) {
        int llenas = (int) Math.round(calificacion);
        llenas = Math.max(0, Math.min(5, llenas));

        StringBuilder estrellas = new StringBuilder();
        for (int indice = 0; indice < 5; indice++) {
            estrellas.append(indice < llenas ? "★" : "☆");
        }
        return estrellas.toString();
    }

    private void actualizarResumen(List<Pelicula> peliculas) {
        int vistas = 0;
        int favoritas = 0;

        for (Pelicula pelicula : peliculas) {
            if (pelicula.isVista()) {
                vistas++;
            }
            if (pelicula.isFavorita()) {
                favoritas++;
            }
        }

        actualizarValorResumen("PELÍCULAS", peliculas.size());
        actualizarValorResumen("VISTAS", vistas);
        actualizarValorResumen("FAVORITAS", favoritas);
    }

    private void actualizarValorResumen(String nombre, int valor) {
        if (getContentPane() == null) {
            return;
        }
        actualizarEtiquetaRecursiva(
                getContentPane(),
                "resumen-" + nombre,
                String.valueOf(valor)
        );
    }

    private void actualizarEtiquetaRecursiva(
            java.awt.Container contenedor,
            String nombre,
            String texto
    ) {
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof JLabel
                    && nombre.equals(componente.getName())) {
                ((JLabel) componente).setText(texto);
            }
            if (componente instanceof java.awt.Container) {
                actualizarEtiquetaRecursiva(
                        (java.awt.Container) componente,
                        nombre,
                        texto
                );
            }
        }
    }

    private void actualizarEstadoSeleccion() {
        int fila = tablaPeliculas.getSelectedRow();

        if (fila < 0) {
            seleccionarPelicula(null);
            return;
        }

        int id = (Integer) modeloTabla.getValueAt(fila, 0);
        try {
            seleccionarPelicula(gestorPeliculas.consultar(id));
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo seleccionar la película: "
                    + excepcion.getMessage()
            );
        }
    }

    private void seleccionarPelicula(Pelicula pelicula) {
        peliculaSeleccionada = pelicula;
        boolean seleccionada = pelicula != null;

        botonMarcarVista.setEnabled(seleccionada);
        botonCambiarFavorita.setEnabled(seleccionada);
        botonNuevaResena.setEnabled(seleccionada);
        botonVerResenas.setEnabled(seleccionada);
        botonAbrirTrailer.setEnabled(seleccionada);

        if (!seleccionada) {
            etiquetaSeleccion.setText("Selecciona una película");
            etiquetaEstado.setText("Listo");
            return;
        }

        etiquetaSeleccion.setText(pelicula.getTitulo());
        botonMarcarVista.setText(
                pelicula.isVista() ? "Mover a Por ver" : "Marcar como vista"
        );
        botonCambiarFavorita.setText(
                pelicula.isFavorita()
                        ? "Quitar de favoritas"
                        : "Añadir a favoritas"
        );
        etiquetaEstado.setText("Seleccionada: " + pelicula.getTitulo());
    }

    private void cambiarEstadoVista() {
        if (peliculaSeleccionada == null) {
            return;
        }

        peliculaSeleccionada.setVista(!peliculaSeleccionada.isVista());
        guardarPeliculaSeleccionada(
                peliculaSeleccionada.isVista()
                        ? "Película agregada al Diario."
                        : "Película movida a Por ver."
        );
    }

    private void cambiarEstadoFavorita() {
        if (peliculaSeleccionada == null) {
            return;
        }

        peliculaSeleccionada.setFavorita(!peliculaSeleccionada.isFavorita());
        guardarPeliculaSeleccionada(
                peliculaSeleccionada.isFavorita()
                        ? "Película agregada a Favoritas."
                        : "Película quitada de Favoritas."
        );
    }

    private void guardarPeliculaSeleccionada(String mensaje) {
        try {
            if (!gestorPeliculas.modificar(peliculaSeleccionada)) {
                mostrarError("No se encontró la película para actualizar.");
                return;
            }

            peliculaSeleccionada = null;
            seleccionarPelicula(null);
            cargarCatalogo();
            etiquetaEstado.setText(mensaje);
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo guardar el cambio: "
                    + excepcion.getMessage()
            );
        }
    }

    private void escribirResena() {
        if (peliculaSeleccionada == null) {
            return;
        }

        DateTimeFormatter formatoFecha =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");
        JTextField fechaVista = new JTextField(
                LocalDate.now().format(formatoFecha), 12
        );
        JComboBox<Integer> puntuacion = new JComboBox<Integer>(
                new Integer[]{1, 2, 3, 4, 5}
        );

        JTextArea comentario = new JTextArea(4, 30);
        comentario.setLineWrap(true);
        comentario.setWrapStyleWord(true);
        comentario.setBackground(COLOR_PANEL_CLARO);
        comentario.setForeground(COLOR_TEXTO);
        comentario.setCaretColor(COLOR_ACENTO);
        comentario.setBorder(BorderFactory.createEmptyBorder(6, 7, 6, 7));

        fechaVista.setBackground(COLOR_PANEL_CLARO);
        fechaVista.setForeground(COLOR_TEXTO);
        fechaVista.setCaretColor(COLOR_ACENTO);
        puntuacion.setBackground(COLOR_PANEL_CLARO);
        puntuacion.setForeground(COLOR_TEXTO);

        JLabel vistaPrevia = new JLabel(
                "Sin imagen",
                SwingConstants.CENTER
        );
        vistaPrevia.setOpaque(true);
        vistaPrevia.setBackground(COLOR_PANEL_CLARO);
        vistaPrevia.setForeground(COLOR_SECUNDARIO);
        vistaPrevia.setPreferredSize(new Dimension(76, 96));
        vistaPrevia.setBorder(
                BorderFactory.createLineBorder(new Color(66, 67, 75))
        );

        final File[] imagenElegida = new File[1];
        JButton botonImagen = crearBotonAccion("Adjuntar imagen…");
        botonImagen.addActionListener(evento -> {
            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Elegir imagen para la reseña");
            selector.setFileFilter(new FileNameExtensionFilter(
                    "Imágenes (JPG, PNG o GIF)",
                    "jpg", "jpeg", "png", "gif"
            ));

            if (selector.showOpenDialog(this)
                    == JFileChooser.APPROVE_OPTION) {
                File archivo = selector.getSelectedFile();

                try {
                    java.awt.image.BufferedImage imagen =
                            ImageIO.read(archivo);
                    if (imagen == null) {
                        mostrarError(
                                "El archivo seleccionado no es una imagen válida."
                        );
                        return;
                    }

                    imagenElegida[0] = archivo;
                    Image miniatura = imagen.getScaledInstance(
                            70, 90, Image.SCALE_SMOOTH
                    );
                    vistaPrevia.setText("");
                    vistaPrevia.setIcon(new ImageIcon(miniatura));
                } catch (IOException excepcion) {
                    mostrarError(
                            "No se pudo abrir la imagen: "
                            + excepcion.getMessage()
                    );
                }
            }
        });

        JPanel adjunto = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );
        adjunto.setOpaque(false);
        adjunto.add(botonImagen);
        adjunto.add(vistaPrevia);

        JCheckBox spoilers =
                new JCheckBox("Esta reseña contiene spoilers");
        spoilers.setOpaque(false);
        spoilers.setForeground(COLOR_TEXTO);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(COLOR_PANEL);
        formulario.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );
        formulario.setPreferredSize(new Dimension(520, 340));

        agregarCampoResena(
                formulario, 0, "Fecha en que la viste", fechaVista
        );
        agregarCampoResena(formulario, 1, "Calificación", puntuacion);

        JScrollPane scrollComentario = new JScrollPane(comentario);
        scrollComentario.setPreferredSize(new Dimension(340, 92));
        agregarCampoResena(
                formulario, 2, "Tu reseña", scrollComentario
        );
        agregarCampoResena(
                formulario, 3, "Imagen (opcional)", adjunto
        );

        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.gridy = 4;
        restricciones.gridwidth = 2;
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.insets = new Insets(4, 6, 4, 6);
        formulario.add(spoilers, restricciones);

        UIManager.put("OptionPane.background", COLOR_PANEL);
        UIManager.put("Panel.background", COLOR_PANEL);
        UIManager.put("Button.background", COLOR_PANEL_CLARO);
        UIManager.put("Button.foreground", COLOR_TEXTO);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Registrar película: " + peliculaSeleccionada.getTitulo(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String fecha = fechaVista.getText().trim();
        try {
            LocalDate.parse(
                    fecha,
                    DateTimeFormatter.ofPattern("dd/MM/uuuu")
                            .withResolverStyle(ResolverStyle.STRICT)
            );
        } catch (java.time.DateTimeException excepcion) {
            mostrarError(
                    "La fecha debe existir y usar el formato DD/MM/AAAA."
            );
            return;
        }

        String texto = ValidadorRegex.normalizarEspacios(
                comentario.getText()
        );
        if (!ValidadorRegex.validarTextoObligatorio(
                texto, Resena.LONGITUD_COMENTARIO)) {
            mostrarError("Escribe una reseña de hasta 150 caracteres.");
            return;
        }

        int estrellas = (Integer) puntuacion.getSelectedItem();
        String rutaImagen = "";

        try {
            if (imagenElegida[0] != null) {
                rutaImagen = guardarImagenResena(imagenElegida[0]);
            }

            Resena resena = new Resena(
                    0,
                    peliculaSeleccionada.getId(),
                    "Yo",
                    rutaImagen,
                    fecha,
                    estrellas,
                    texto,
                    spoilers.isSelected()
            );

            gestorResenas.agregar(resena);
            recalcularCalificacion(peliculaSeleccionada);
            gestorPeliculas.modificar(peliculaSeleccionada);

            String titulo = peliculaSeleccionada.getTitulo();
            peliculaSeleccionada = null;
            seleccionarPelicula(null);
            cargarCatalogo();
            etiquetaEstado.setText("Registro guardado para " + titulo + ".");
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo guardar el registro: "
                    + excepcion.getMessage()
            );
        }
    }

    private void agregarCampoResena(
            JPanel formulario,
            int fila,
            String nombre,
            Component campo
    ) {
        GridBagConstraints etiqueta = new GridBagConstraints();
        etiqueta.gridx = 0;
        etiqueta.gridy = fila;
        etiqueta.anchor = GridBagConstraints.FIRST_LINE_START;
        etiqueta.insets = new Insets(5, 6, 5, 10);

        JLabel texto = new JLabel(nombre);
        texto.setForeground(COLOR_TEXTO);
        formulario.add(texto, etiqueta);

        GridBagConstraints valor = new GridBagConstraints();
        valor.gridx = 1;
        valor.gridy = fila;
        valor.weightx = 1.0;
        valor.fill = campo instanceof JScrollPane
                ? GridBagConstraints.BOTH
                : GridBagConstraints.HORIZONTAL;
        valor.anchor = GridBagConstraints.LINE_START;
        valor.insets = new Insets(4, 4, 4, 6);

        if (campo instanceof JScrollPane) {
            valor.weighty = 1.0;
        }

        formulario.add(campo, valor);
    }

    private String guardarImagenResena(File origen) throws IOException {
        String nombre = origen.getName();
        int punto = nombre.lastIndexOf('.');
        if (punto < 0) {
            throw new IOException("La imagen debe ser JPG, PNG o GIF.");
        }

        String extension = nombre.substring(punto + 1)
                .toLowerCase(Locale.ROOT);
        if (!extension.equals("jpg")
                && !extension.equals("jpeg")
                && !extension.equals("png")
                && !extension.equals("gif")) {
            throw new IOException("La imagen debe ser JPG, PNG o GIF.");
        }

        File carpeta = new File("RottenPeachData", "r");
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de imágenes.");
        }

        String nombreGuardado = "img"
                + Long.toString(System.nanoTime(), 36)
                + "." + extension;
        String rutaRelativa = "r/" + nombreGuardado;

        if (rutaRelativa.length() > Resena.LONGITUD_RUTA_IMAGEN) {
            throw new IOException("La ruta de imagen es demasiado larga.");
        }

        Files.copy(
                origen.toPath(),
                new File(carpeta, nombreGuardado).toPath(),
                StandardCopyOption.REPLACE_EXISTING
        );

        return rutaRelativa;
    }

    private void recalcularCalificacion(Pelicula pelicula)
            throws IOException {
        List<Resena> resenas =
                gestorResenas.listarActivasPorPelicula(
                        pelicula.getId()
                );

        int suma = 0;
        for (Resena resena : resenas) {
            suma += resena.getPuntuacion();
        }

        pelicula.setCalificacionPromedio(
                resenas.isEmpty()
                        ? 0.0
                        : (double) suma / resenas.size()
        );
    }

    private void verResenas() {
        if (peliculaSeleccionada == null) {
            return;
        }

        try {
            List<Resena> resenas =
                    gestorResenas.listarActivasPorPelicula(
                            peliculaSeleccionada.getId()
                    );

            if (resenas.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Todavía no hay reseñas para esta película.",
                        "Reseñas",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JPanel lista = new JPanel();
            lista.setBackground(COLOR_FONDO);
            lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));

            for (Resena resena : resenas) {
                JPanel tarjeta = new JPanel(new BorderLayout(10, 6));
                tarjeta.setBackground(COLOR_PANEL);
                tarjeta.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        COLOR_PANEL_CLARO
                                ),
                                BorderFactory.createEmptyBorder(
                                        10, 12, 10, 12
                                )
                        )
                );
                tarjeta.setAlignmentX(LEFT_ALIGNMENT);

                JLabel encabezado = new JLabel(
                        "Vista el " + resena.getFecha()
                        + "    ·    " + resena.getPuntuacion() + "/5"
                );
                encabezado.setForeground(COLOR_ACENTO);
                encabezado.setFont(
                        new Font("SansSerif", Font.BOLD, 13)
                );

                JTextArea texto = new JTextArea(resena.getComentario());
                texto.setEditable(false);
                texto.setLineWrap(true);
                texto.setWrapStyleWord(true);
                texto.setOpaque(false);
                texto.setForeground(COLOR_TEXTO);
                texto.setFont(new Font("SansSerif", Font.PLAIN, 13));

                JPanel contenido = new JPanel(new BorderLayout(0, 6));
                contenido.setOpaque(false);
                contenido.add(encabezado, BorderLayout.NORTH);
                contenido.add(texto, BorderLayout.CENTER);

                if (resena.isContieneSpoilers()) {
                    JLabel aviso = new JLabel("Contiene spoilers");
                    aviso.setForeground(COLOR_SECUNDARIO);
                    contenido.add(aviso, BorderLayout.SOUTH);
                }

                tarjeta.add(contenido, BorderLayout.CENTER);

                File imagen = resolverImagenResena(
                        resena.getRutaImagen()
                );
                if (imagen != null && imagen.isFile()) {
                    ImageIcon original =
                            new ImageIcon(imagen.getAbsolutePath());
                    Image miniatura = original.getImage().getScaledInstance(
                            90, 115, Image.SCALE_SMOOTH
                    );
                    JLabel etiquetaImagen =
                            new JLabel(new ImageIcon(miniatura));
                    etiquetaImagen.setBorder(
                            BorderFactory.createLineBorder(
                                    COLOR_PANEL_CLARO
                            )
                    );
                    tarjeta.add(etiquetaImagen, BorderLayout.EAST);
                }

                lista.add(tarjeta);
                lista.add(Box.createVerticalStrut(8));
            }

            JScrollPane scroll = new JScrollPane(lista);
            scroll.setPreferredSize(new Dimension(560, 390));
            scroll.getViewport().setBackground(COLOR_FONDO);

            JOptionPane.showMessageDialog(
                    this,
                    scroll,
                    "Diario y reseñas: "
                    + peliculaSeleccionada.getTitulo(),
                    JOptionPane.PLAIN_MESSAGE
            );
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudieron cargar las reseñas: "
                    + excepcion.getMessage()
            );
        }
    }

    private File resolverImagenResena(String ruta) throws IOException {
        if (ruta == null || ruta.trim().isEmpty()) {
            return null;
        }

        File carpetaDatos =
                new File("RottenPeachData").getCanonicalFile();
        File imagen = new File(
                carpetaDatos,
                ruta.replace('/', File.separatorChar)
        ).getCanonicalFile();

        String prefijo = carpetaDatos.getPath() + File.separator;
        if (!imagen.getPath().startsWith(prefijo)) {
            return null;
        }

        return imagen;
    }

    private void abrirTrailerDeFilaSeleccionada() {
        int fila = tablaPeliculas.getSelectedRow();
        if (fila < 0) {
            return;
        }

        int id = (Integer) modeloTabla.getValueAt(fila, 0);
        try {
            abrirTrailer(gestorPeliculas.consultar(id));
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo consultar la película: "
                    + excepcion.getMessage()
            );
        }
    }

    private void abrirTrailer(Pelicula pelicula) {
        if (pelicula == null
                || pelicula.getUrlTrailer() == null
                || pelicula.getUrlTrailer().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Esta película no tiene un enlace de tráiler.",
                    "Tráiler no disponible",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            if (!Desktop.isDesktopSupported()) {
                throw new IOException(
                        "El sistema no permite abrir el navegador."
                );
            }

            Desktop.getDesktop().browse(
                    URI.create(pelicula.getUrlTrailer())
            );
        } catch (Exception excepcion) {
            mostrarError(
                    "No se pudo abrir el tráiler: "
                    + excepcion.getMessage()
            );
        }
    }

    private void importarCatalogo() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar catalogo_base.csv");

        if (selector.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        barraProgreso.setValue(0);
        barraProgreso.setString("Preparando importación");

        TareaImportacionMasiva tarea =
                new TareaImportacionMasiva(
                        selector.getSelectedFile(),
                        gestorCatalogoCSV,
                        gestorPeliculas,
                        barraProgreso
                );

        Thread hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                tarea.run();

                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        cargarCatalogo();
                    }
                });
            }
        }, "RottenPeach-ImportacionCSV");

        hilo.start();
    }

    private void exportarReporte() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte de Rotten Peach");

        if (selector.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            gestorCatalogoCSV.exportarReporteTexto(
                    selector.getSelectedFile(),
                    gestorPeliculas
            );

            JOptionPane.showMessageDialog(
                    this,
                    "El reporte se exportó correctamente.",
                    "Exportación completada",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException excepcion) {
            mostrarError(
                    "No se pudo exportar el reporte: "
                    + excepcion.getMessage()
            );
        }
    }

    private String escaparHtml(String texto) {
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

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