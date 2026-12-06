/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import com.mycompany.grafo_261147.Arista;
import com.mycompany.grafo_261147.Grafo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Panel que muestra el mapa de Sonora como fondo y dibuja encima el grafo de
 * ciudades. La posición de cada vértice se toma de {@link DatosSonora}, por lo
 * que el dibujo siempre corresponde al grafo recibido.
 *
 * <p>Con un clic se selecciona la ciudad o la arista más cercana al puntero.
 * Solo puede existir una selección: al seleccionar otro elemento, el anterior
 * deja de resaltarse; al hacer clic en una zona vacía se limpia.</p>
 *
 * @author EdgarUrias
 */
public class PanelMapaSonora extends JPanel {
    private List<Arista<String>> aristasResaltadas = List.of();
    private Map<String, String> infoNodos = Map.of();   

    /** Clases de elementos que pueden seleccionarse en el mapa. */
    public enum TipoElemento {
        //ciudad
        VERTICE,
        //carretera
        ARISTA
    }

    /**
     * Elemento resaltado en el mapa.
     *
     * @param tipo    clase de elemento seleccionado
     * @param vertice nombre de la ciudad, cuando el elemento es un vértice
     * @param origen  ciudad de origen, cuando el elemento es una arista
     * @param destino ciudad de destino, cuando el elemento es una arista
     */
    public record Seleccion(TipoElemento tipo, String vertice, String origen, String destino) {

        /**
         * Describe la selección para mostrarla en la barra de estado.
         *
         * @return texto con la ciudad o la arista seleccionada
         */
        public String descripcion() {
            if (tipo == TipoElemento.VERTICE) {
                return "Ciudad seleccionada: " + vertice;
            }
            return "Arista seleccionada: " + origen + " — " + destino;
        }
    }

    /**
     * Escala y desplazamiento aplicados al mapa dentro del panel.
     *
     * @param escala          factor de escala uniforme
     * @param desplazamientoX margen horizontal para centrar la imagen
     * @param desplazamientoY margen vertical para centrar la imagen
     */
    private record Transformacion(double escala, double desplazamientoX, double desplazamientoY) {
    }

    private static final Color COLOR_FONDO = new Color(0xFFFAE5);
    private static final Color COLOR_ARISTA = new Color(35, 70, 110, 190);
    private static final Color COLOR_VERTICE = new Color(25, 120, 220, 200);
    private static final Color COLOR_RESALTADO = new Color(255, 90, 20);
    private static final Color COLOR_TEXTO = new Color(20, 35, 60);
    private static final int RADIO = 8;
    private static final int TOLERANCIA_ARISTA = 6;

    private final Grafo<String> grafo;
    private final BufferedImage imagen;
    private Seleccion seleccion;
    private Consumer<Seleccion> alSeleccionar;

    /**
     * Crea el panel para el grafo indicado.
     *
     * @param grafo grafo de ciudades que se desea mostrar
     * @throws NullPointerException si {@code grafo} es {@code null}
     * @throws IllegalStateException si no se puede cargar el mapa o si el
     *         grafo y el mapa no están sincronizados
     */
    public PanelMapaSonora(Grafo<String> grafo) {
        this.grafo = Objects.requireNonNull(grafo, "El grafo no puede ser null");
        DatosSonora.verificarSincronizacion(grafo);
        this.imagen = cargarImagen();

        setBackground(COLOR_FONDO);
        setPreferredSize(new Dimension(imagen.getWidth(), imagen.getHeight()));
        addMouseListener(new MouseAdapter() {
            /**
             * Delega el clic al selector de elementos del mapa.
             *
             * @param evento evento de clic del ratón
             */
            @Override
            public void mouseClicked(MouseEvent evento) {
                procesarClic(evento);
            }
        });
    }

    /**
     * Carga la imagen del mapa desde los recursos del proyecto.
     *
     * @return imagen cargada
     * @throws IllegalStateException si el archivo no existe o no se puede leer
     */
    private static BufferedImage cargarImagen() {
        URL url = PanelMapaSonora.class.getResource("/images/mapaSonora.png");
        if (url == null) {
            throw new IllegalStateException("No se encontró resources/images/mapaSonora.png");
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el mapa de Sonora", e);
        }
    }

    /**
     * Devuelve el grafo que se está mostrando.
     *
     * @return grafo asociado al panel
     */
    public Grafo<String> getGrafo() {
        return grafo;
    }

    /**
     * Devuelve el elemento resaltado en este momento.
     *
     * @return la selección actual, o {@code null} si no hay ninguna
     */
    public Seleccion getSeleccion() {
        return seleccion;
    }

    /**
     * Cambia el elemento resaltado. Solo existe una selección a la vez.
     *
     * @param nueva selección que se desea mostrar, o {@code null} para limpiar
     */
    public void setSeleccion(Seleccion nueva) {
        seleccion = nueva;
        repaint();
        if (alSeleccionar != null) {
            alSeleccionar.accept(nueva);
        }
    }

    /**
     * Registra un receptor que se avisa cada vez que cambia la selección.
     *
     * @param listener receptor de la nueva selección, o {@code null} para quitarlo
     */
    public void setSeleccionListener(Consumer<Seleccion> listener) {
        alSeleccionar = listener;
    }

    /**
     * Dibuja el mapa, las aristas y después los vértices.
     *
     * @param g contexto gráfico proporcionado por Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Transformacion t = transformacion();
            g2.drawImage(imagen,
                    (int) Math.round(t.desplazamientoX()),
                    (int) Math.round(t.desplazamientoY()),
                    (int) Math.round(imagen.getWidth() * t.escala()),
                    (int) Math.round(imagen.getHeight() * t.escala()),
                    this);

            dibujarAristas(g2, t);
            dibujarVertices(g2, t);
        } finally {
            g2.dispose();
        }
    }

    /**
     * Traza las aristas del grafo y su distancia en kilómetros.
     *
     * @param g2 contexto gráfico
     * @param t  transformación aplicada al mapa
     */
    private void dibujarAristas(Graphics2D g2, Transformacion t) {
        List<String> vertices = grafo.obtenerVertices();
        Map<String, Integer> indices = indiceDeVertices(vertices);
        Set<String> resaltadasPorAlgoritmo = clavesAristasResaltadas();

        for (int i = 0; i < vertices.size(); i++) {
            String origen = vertices.get(i);
            for (String destino : grafo.getAdyacentesDe(origen)) {
                Integer j = indices.get(destino);
                if (j == null || j.equals(i)) {
                    continue; // auto-aristas
                }
                if (!grafo.esDirigido() && j <= i) {
                    continue; // en no dirigido, la arista aparece en ambos sentidos
                }

                Point2D p1 = puntoPantalla(origen, t);
                Point2D p2 = puntoPantalla(destino, t);
                boolean resaltada = resaltadasPorAlgoritmo.contains(claveArista(origen, destino))
                        || (seleccion != null
                                && seleccion.tipo() == TipoElemento.ARISTA
                                && esMismaArista(seleccion, origen, destino));

                g2.setColor(resaltada ? COLOR_RESALTADO : COLOR_ARISTA);
                g2.setStroke(new BasicStroke(resaltada ? 4f : 1.6f));
                g2.draw(new Line2D.Double(p1, p2));
                dibujarDistancia(g2, p1, p2, grafo.getPeso(origen, destino), resaltada);
            }
        }
    }

    /**
     * Dibuja la etiqueta con la distancia de una arista.
     *
     * @param g2        contexto gráfico
     * @param p1        extremo de origen en pantalla
     * @param p2        extremo de destino en pantalla
     * @param peso      distancia en kilómetros
     * @param resaltada si la arista está seleccionada
     */
    private void dibujarDistancia(Graphics2D g2, Point2D p1, Point2D p2,
            double peso, boolean resaltada) {
        if (Double.isNaN(peso)) {
            return;
        }

        String valor = peso == Math.rint(peso)
                ? String.valueOf((int) peso)
                : String.valueOf(peso);
        String texto = valor + " km";
        FontMetrics fuentes = g2.getFontMetrics();
        int ancho = fuentes.stringWidth(texto);
        int x = (int) Math.round((p1.getX() + p2.getX()) / 2 - ancho / 2.0);
        int y = (int) Math.round((p1.getY() + p2.getY()) / 2 + fuentes.getAscent() / 2.0);

        g2.setColor(new Color(255, 255, 255, 210));
        g2.fillRect(x - 3, y - fuentes.getAscent() - 2,
                ancho + 6, fuentes.getAscent() + fuentes.getDescent() + 4);
        g2.setColor(resaltada ? COLOR_RESALTADO : COLOR_TEXTO);
        g2.drawString(texto, x, y);
    }

    /**
     * Crea el conjunto de claves de las aristas resaltadas por un algoritmo.
     *
     * @return claves de aristas, sin importar el orden de sus extremos
     */
    private Set<String> clavesAristasResaltadas() {
        Set<String> claves = new HashSet<>();
        for (Arista<String> arista : aristasResaltadas) {
            claves.add(claveArista(arista.origen(), arista.destino()));
        }
        return claves;
    }

    /**
     * Construye una clave para una arista que no depende del orden de extremos.
     *
     * @param a primera ciudad
     * @param b segunda ciudad
     * @return clave de la arista
     */
    private String claveArista(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a;
    }

    /**
     * Dibuja una etiqueta con el nivel o el orden de descubrimiento sobre la
     * ciudad, usando el color de resaltado.
     *
     * @param g2    contexto gráfico
     * @param punto posición de la ciudad en pantalla
     * @param texto número que se muestra sobre la ciudad
     */
    private void dibujarEtiqueta(Graphics2D g2, Point2D punto, String texto) {
        FontMetrics fuentes = g2.getFontMetrics();
        int ancho = fuentes.stringWidth(texto) + 8;
        int alto = fuentes.getAscent() + fuentes.getDescent() + 4;
        int x = (int) Math.round(punto.getX() - ancho / 2.0);
        int y = (int) Math.round(punto.getY() - alto / 2.0);

        g2.setColor(new Color(255, 255, 255, 235));
        g2.fillRoundRect(x, y, ancho, alto, 6, 6);
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(COLOR_RESALTADO);
        g2.drawRoundRect(x, y, ancho, alto, 6, 6);
        g2.drawString(texto, x + 4, y + fuentes.getAscent() + 2);
    }

    /**
     * Dibuja los marcadores de las ciudades sobre el mapa.
     *
     * @param g2 contexto gráfico
     * @param t  transformación aplicada al mapa
     */
    private void dibujarVertices(Graphics2D g2, Transformacion t) {
        for (String vertice : grafo.obtenerVertices()) {
            Point2D p = puntoPantalla(vertice, t);
            boolean resaltado = seleccion != null
                    && seleccion.tipo() == TipoElemento.VERTICE
                    && vertice.equals(seleccion.vertice());
            int radio = resaltado ? RADIO + 5 : RADIO;
            int x = (int) Math.round(p.getX() - radio);
            int y = (int) Math.round(p.getY() - radio);

            g2.setColor(resaltado ? COLOR_RESALTADO : COLOR_VERTICE);
            g2.fillOval(x, y, radio * 2, radio * 2);
            g2.setColor(resaltado ? Color.WHITE : new Color(20, 50, 85));
            g2.setStroke(new BasicStroke(resaltado ? 3f : 1.5f));
            g2.drawOval(x, y, radio * 2, radio * 2);

            String etiqueta = infoNodos.get(vertice);
            if (etiqueta != null) {
                dibujarEtiqueta(g2, p, etiqueta);
            }
        }
    }

    /**
     * Selecciona el vértice o la arista más cercana al clic.
     *
     * @param evento evento de clic del ratón
     */
    private void procesarClic(MouseEvent evento) {
        Transformacion t = transformacion();
        Point2D clic = new Point2D.Double(evento.getX(), evento.getY());

        String verticeCercano = null;
        double mejorDistancia = Double.MAX_VALUE;
        for (String vertice : grafo.obtenerVertices()) {
            double distancia = clic.distance(puntoPantalla(vertice, t));
            if (distancia <= RADIO + 6 && distancia < mejorDistancia) {
                mejorDistancia = distancia;
                verticeCercano = vertice;
            }
        }
        if (verticeCercano != null) {
            setSeleccion(new Seleccion(TipoElemento.VERTICE, verticeCercano, null, null));
            return;
        }

        List<String> vertices = grafo.obtenerVertices();
        Map<String, Integer> indices = indiceDeVertices(vertices);
        String origenCercano = null;
        String destinoCercano = null;
        mejorDistancia = Double.MAX_VALUE;

        for (int i = 0; i < vertices.size(); i++) {
            String origen = vertices.get(i);
            for (String destino : grafo.getAdyacentesDe(origen)) {
                Integer j = indices.get(destino);
                if (j == null || j.equals(i)) {
                    continue;
                }
                if (!grafo.esDirigido() && j <= i) {
                    continue;
                }

                double distancia = distanciaASegmento(
                        clic, puntoPantalla(origen, t), puntoPantalla(destino, t));
                if (distancia <= TOLERANCIA_ARISTA && distancia < mejorDistancia) {
                    mejorDistancia = distancia;
                    origenCercano = origen;
                    destinoCercano = destino;
                }
            }
        }

        if (origenCercano != null) {
            setSeleccion(new Seleccion(TipoElemento.ARISTA, null, origenCercano, destinoCercano));
        } else {
            setSeleccion(null);
        }
    }

    /**
     * Convierte una coordenada de la imagen en una coordenada del panel.
     *
     * @param vertice ciudad que se desea proyectar
     * @param t       transformación aplicada al mapa
     * @return punto en coordenadas del panel
     */
    private Point2D puntoPantalla(String vertice, Transformacion t) {
        Point punto = DatosSonora.ubicacion(vertice);
        return new Point2D.Double(
                t.desplazamientoX() + punto.x * t.escala(),
                t.desplazamientoY() + punto.y * t.escala());
    }

    /**
     * Calcula la escala y el desplazamiento necesarios para centrar el mapa.
     *
     * @return transformación actual
     */
    private Transformacion transformacion() {
        double ancho = Math.max(1, getWidth());
        double alto = Math.max(1, getHeight());
        double escala = Math.min(ancho / imagen.getWidth(), alto / imagen.getHeight());
        return new Transformacion(
                escala,
                (ancho - imagen.getWidth() * escala) / 2,
                (alto - imagen.getHeight() * escala) / 2);
    }

    /**
     * Crea un mapa de posición por cada vértice.
     *
     * @param vertices vértices del grafo
     * @return mapa de ciudad a índice de inserción
     */
    private Map<String, Integer> indiceDeVertices(List<String> vertices) {
        Map<String, Integer> indices = new HashMap<>();
        for (int i = 0; i < vertices.size(); i++) {
            indices.put(vertices.get(i), i);
        }
        return indices;
    }

    /**
     * Indica si una selección de arista corresponde al par indicado, en
     * cualquier orden.
     *
     * @param seleccion selección que se compara
     * @param a         primera ciudad
     * @param b         segunda ciudad
     * @return {@code true} si representan la misma arista
     */
    private boolean esMismaArista(Seleccion seleccion, String a, String b) {
        return (seleccion.origen().equals(a) && seleccion.destino().equals(b))
                || (seleccion.origen().equals(b) && seleccion.destino().equals(a));
    }

    /**
     * Calcula la distancia de un punto a un segmento de recta.
     *
     * @param punto punto de consulta
     * @param a     extremo del segmento
     * @param b     extremo del segmento
     * @return distancia mínima en píxeles
     */
    private double distanciaASegmento(Point2D punto, Point2D a, Point2D b) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double longitudCuadrada = dx * dx + dy * dy;
        if (longitudCuadrada == 0) {
            return punto.distance(a);
        }

        double factor = ((punto.getX() - a.getX()) * dx
                + (punto.getY() - a.getY()) * dy) / longitudCuadrada;
        factor = Math.max(0, Math.min(1, factor));
        return punto.distance(a.getX() + factor * dx, a.getY() + factor * dy);
    }

    /**
     * Muestra en el mapa el resultado de un algoritmo: resalta las aristas
     * indicadas y dibuja sobre cada ciudad su etiqueta correspondiente.
     *
     * @param aristas         aristas que deben aparecer resaltadas
     * @param infoPorCiudad   texto que se dibuja sobre cada ciudad
     */
    public void mostrarResultadoAlgoritmo(List<Arista<String>> aristas,
            Map<String, String> infoPorCiudad) {
        this.aristasResaltadas = (aristas != null) ? List.copyOf(aristas) : List.of();
        this.infoNodos = (infoPorCiudad != null) ? new HashMap<>(infoPorCiudad) : Map.of();
        repaint();
    }

    /**
     * Quita del mapa las aristas resaltadas y las etiquetas de ciudades.
     */
    public void limpiarResultados() {
        this.aristasResaltadas = List.of();
        this.infoNodos = Map.of();
        repaint();
    }
}