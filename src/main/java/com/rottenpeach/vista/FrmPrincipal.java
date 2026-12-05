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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;


/**
 *Ventana principal de Rotten Peach.
 * @author Alex Pyve
 */
public class FrmPrincipal extends JFrame{
/** Colores principales de la interfaz. */
    private static final Color COLOR_FONDO =
            new Color(18, 19, 23);
    private static final Color COLOR_PANEL =
            new Color(29, 30, 36);
    private static final Color COLOR_PANEL_CLARO =
            new Color(38, 39, 46);
    private static final Color COLOR_TEXTO =
            new Color(242, 237, 239);
    private static final Color COLOR_SECUNDARIO =
            new Color(157, 153, 161);
    private static final Color COLOR_ACENTO =
            new Color(238, 143, 183);
    private static final Color COLOR_ESTRELLA =
            new Color(81, 211, 139);

    /** Gestor del archivo de películas. */
    private final GestorPeliculasRAF gestorPeliculas;

    /** Gestor del archivo de reseñas. */
    private final GestorResenasRAF gestorResenas;

    /** Importador y exportador CSV. */
    private final GestorCatalogoCSV gestorCatalogoCSV;

    /** Modelo de la tabla de películas. */
    private final DefaultTableModel modeloTabla;

    /** Tabla conservada para consulta tabular del catálogo. */
    private final JTable tablaPeliculas;

    /** Área que contiene las tarjetas de pósteres. */
    private final JPanel panelGaleria;

    /** Campo de búsqueda. */
    private final JTextField campoBusqueda;

    /** Texto de estado inferior. */
    private final JLabel etiquetaEstado;

    /** Barra de progreso de importación. */
    private final JProgressBar barraProgreso;

    /** Encabezado de la sección actual. */
    private final JLabel etiquetaTituloVista;

    /** Filtro actual de navegación. */
    private String vistaActual;

    /**
     * Crea e inicializa la ventana principal.
     *
     * @throws IOException si no se pueden preparar las carpetas o los gestores
     */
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

    /**
     * Aplica colores oscuros y tipografía a los componentes principales.
     */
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

    /**
     * Construye la navegación lateral, encabezado, galería y tabla.
     */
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

    /**
     * Crea la barra lateral de navegación.
     *
     * @return panel de navegación
     */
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

    /**
     * Añade un botón de navegación a la barra lateral.
     *
     * @param barra panel lateral que recibirá el botón
     * @param nombre nombre de la sección
     */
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

    /**
     * Crea el encabezado, resumen y pestañas principales.
     *
     * @return panel central de la ventana
     */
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
        centro.add(resumen, BorderLayout.NORTH);
        centro.add(pestanas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 5));
        pie.setOpaque(false);
        barraProgreso.setStringPainted(true);
        barraProgreso.setString("Importación CSV");
        pie.add(barraProgreso, BorderLayout.NORTH);
        etiquetaEstado.setForeground(COLOR_SECUNDARIO);
        pie.add(etiquetaEstado, BorderLayout.SOUTH);

        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(pie, BorderLayout.SOUTH);

        return contenido;
    }

    /**
     * Crea los indicadores resumidos del catálogo.
     *
     * @return panel con el total, películas vistas y favoritas
     */
    private JPanel crearPanelResumen() {
        JPanel resumen = new JPanel(new GridLayout(1, 3, 10, 0));
        resumen.setOpaque(false);
        resumen.setPreferredSize(new Dimension(100, 68));

        resumen.add(crearTarjetaResumen("PELÍCULAS", "0"));
        resumen.add(crearTarjetaResumen("VISTAS", "0"));
        resumen.add(crearTarjetaResumen("FAVORITAS", "0"));

        return resumen;
    }

    /**
     * Crea una tarjeta para un indicador.
     *
     * @param titulo nombre del indicador
     * @param valor valor inicial
     * @return tarjeta visual
     */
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

    /**
     * Construye el menú Archivo.
     *
     * @return barra de menú configurada
     */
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

    /**
     * Cambia la sección seleccionada y vuelve a filtrar el catálogo.
     *
     * @param nombre nombre de la sección
     */
    private void cambiarVista(String nombre) {
        vistaActual = nombre;
        etiquetaTituloVista.setText(
                nombre.equals("Catálogo") ? "Tu catálogo" : nombre
        );
        cargarCatalogo();
    }

    /**
     * Carga, filtra y muestra los registros en la galería y la tabla.
     */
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

    /**
     * Comprueba si una película pertenece a la sección actual.
     *
     * @param pelicula película por comprobar
     * @return true si debe aparecer en la vista
     * @throws IOException si falla la consulta de reseñas
     */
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

    /**
     * Comprueba si título, director o género coinciden con la búsqueda.
     *
     * @param pelicula película por comprobar
     * @param filtro texto de búsqueda en minúsculas
     * @return true si coincide o el filtro está vacío
     */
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

    /**
     * Actualiza las filas de la tabla con las películas visibles.
     *
     * @param peliculas registros que se mostrarán
     */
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

    /**
     * Actualiza las tarjetas de pósteres.
     *
     * @param peliculas registros que se mostrarán
     */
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

    /**
     * Crea una tarjeta con póster, título, año, estrellas y director.
     *
     * @param pelicula película representada
     * @return panel de la tarjeta
     */
    private JPanel crearTarjetaPelicula(final Pelicula pelicula) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 7));
        tarjeta.setBackground(COLOR_FONDO);
        tarjeta.setPreferredSize(new Dimension(165, 300));
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel poster = new JLabel(
                "Póster no disponible",
                SwingConstants.CENTER
        );
        poster.setOpaque(true);
        poster.setBackground(COLOR_PANEL_CLARO);
        poster.setForeground(COLOR_SECUNDARIO);
        poster.setFont(new Font("SansSerif", Font.PLAIN, 11));
        poster.setPreferredSize(new Dimension(154, 231));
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

        tarjeta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (evento.getClickCount() == 2) {
                    abrirTrailer(pelicula);
                } else {
                    etiquetaEstado.setText(
                            pelicula.getTitulo()
                            + " · doble clic para abrir el tráiler"
                    );
                }
            }
        });

        cargarImagenPoster(poster, pelicula.getUrlPoster());
        return tarjeta;
    }

    /**
     * Carga un póster en un hilo separado para no congelar Swing.
     *
     * @param etiqueta componente que mostrará la imagen
     * @param direccion URL o ruta local del póster
     */
    private void cargarImagenPoster(
            final JLabel etiqueta,
            String direccion
    ) {
        if (direccion == null || direccion.trim().isEmpty()) {
            return;
        }

        String urlImagen = direccion.trim();
        urlImagen = urlImagen.replace("/w500/", "/w154/");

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

    /**
     * Crea una cadena de estrellas para el promedio de una película.
     *
     * @param calificacion promedio de la película
     * @return estrellas llenas y vacías
     */
    private String crearEstrellas(double calificacion) {
        int llenas = (int) Math.round(calificacion);

        if (llenas < 0) {
            llenas = 0;
        }
        if (llenas > 5) {
            llenas = 5;
        }

        StringBuilder estrellas = new StringBuilder();

        for (int indice = 0; indice < 5; indice++) {
            estrellas.append(indice < llenas ? "★" : "☆");
        }

        return estrellas.toString();
    }

    /**
     * Actualiza los contadores de películas, vistas y favoritas.
     *
     * @param peliculas catálogo activo completo
     */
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

    /**
     * Actualiza el valor de una tarjeta de resumen por su nombre.
     *
     * @param nombre nombre de la tarjeta
     * @param valor número que se mostrará
     */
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

    /**
     * Busca una etiqueta nombrada dentro de un contenedor y actualiza su texto.
     *
     * @param contenedor panel que se recorrerá
     * @param nombre nombre asignado a la etiqueta
     * @param texto nuevo texto
     */
    private void actualizarEtiquetaRecursiva(
            java.awt.Container contenedor,
            String nombre,
            String texto
    ) {
        java.awt.Component[] componentes = contenedor.getComponents();

        for (java.awt.Component componente : componentes) {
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

    /**
     * Actualiza el estado cuando se selecciona una fila de la tabla.
     */
    private void actualizarEstadoSeleccion() {
        int fila = tablaPeliculas.getSelectedRow();

        if (fila >= 0) {
            etiquetaEstado.setText(
                    "Película seleccionada: "
                    + modeloTabla.getValueAt(fila, 1)
            );
        }
    }

    /**
     * Abre el tráiler de la fila seleccionada en el navegador.
     */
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

    /**
     * Abre la URL del tráiler de una película.
     *
     * @param pelicula película cuyo tráiler se abrirá
     */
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

    /**
     * Permite seleccionar un CSV e iniciar su importación en segundo plano.
     */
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

    /**
     * Permite elegir destino y exportar el catálogo como reporte de texto.
     */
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

    /**
     * Escapa caracteres que pueden afectar el HTML de las etiquetas Swing.
     *
     * @param texto texto por escapar
     * @return texto con caracteres HTML escapados
     */
    private String escaparHtml(String texto) {
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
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