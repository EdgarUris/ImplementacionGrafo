/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import com.mycompany.grafo_261147.presentacion.PanelBotonesAlgoritmos.Operacion;
import com.mycompany.grafo_261147.presentacion.PanelMapaSonora.Seleccion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Panel lateral que muestra la explicación del algoritmo pulsado y los
 * indicadores de resultados, en lugar de ventanas emergentes.
 *
 * @author EdgarUrias
 */
public class PanelInformacionAlgoritmos extends JPanel {

    private static final int ANCHO = 400;
    private static final int ALTO = 250;
    private static final Color COLOR_FONDO = new Color(0xCFE8C5);
    private static final Color COLOR_BORDE = new Color(0x8CBF87);
    private static final Color COLOR_TITULO = new Color(0x2F6B3A);

    private final JTextArea explicacion;
    private final JLabel distancias;
    private final JLabel niveles;
    private final JLabel kruskal;
    private final JLabel dfs;

    /**
     * Crea el panel con el texto inicial y los indicadores vacíos.
     */
    public PanelInformacionAlgoritmos() {
        setLayout(new BorderLayout(6, 6));
        javax.swing.border.TitledBorder titulo = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1), "Información y resultados");
        titulo.setTitleColor(COLOR_TITULO);
        setBorder(titulo);
        setBackground(COLOR_FONDO);
        setOpaque(true);
        setPreferredSize(new Dimension(ANCHO, ALTO));

        explicacion = new JTextArea(
                "Selecciona una ciudad y pulsa un botón para ver la explicación.", 5, 40);
        explicacion.setEditable(false);
        explicacion.setLineWrap(true);
        explicacion.setWrapStyleWord(true);
        explicacion.setBackground(Color.WHITE);
        explicacion.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JScrollPane areaConDesplazamiento = new JScrollPane(explicacion);
        areaConDesplazamiento.setBackground(Color.WHITE);
        areaConDesplazamiento.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        areaConDesplazamiento.setPreferredSize(new Dimension(ANCHO - 20, 130));
        add(areaConDesplazamiento, BorderLayout.CENTER);

        JPanel indicadores = new JPanel();
        indicadores.setLayout(new BoxLayout(indicadores, BoxLayout.Y_AXIS));
        indicadores.setOpaque(false);
        indicadores.setAlignmentX(Component.LEFT_ALIGNMENT);

        distancias = crearEtiqueta("Dijkstra: —");
        niveles = crearEtiqueta("BFS: —");
        kruskal = crearEtiqueta("Kruskal: —");
        dfs = crearEtiqueta("DFS: —");
        indicadores.add(dfs);
        indicadores.add(distancias);
        indicadores.add(niveles);
        indicadores.add(kruskal);
        add(indicadores, BorderLayout.SOUTH);
    }

    /**
     * Muestra un texto informativo o de error en el área de explicación.
     *
     * @param texto texto que se desea mostrar
     */
    public void mostrarExplicacion(String texto) {
        explicacion.setText(texto);
        explicacion.setCaretPosition(0);
    }

    /**
     * Actualiza el indicador correspondiente al algoritmo pulsado.
     *
     * @param operacion algoritmo pulsado
     * @param seleccion ciudad seleccionada, o {@code null} si no la hay
     */
    public void actualizar(Operacion operacion, Seleccion seleccion) {
        switch (operacion) {
            case DIJKSTRA -> distancias.setText(
                    seleccion == null
                            ? "Dijkstra: se requiere una ciudad seleccionada"
                            : "Dijkstra desde " + seleccion.vertice()
                                    + ": distancias pendientes");
            case BFS -> niveles.setText(
                    seleccion == null
                            ? "BFS: se requiere una ciudad seleccionada"
                            : "BFS desde " + seleccion.vertice() + ": niveles pendientes");
            case KRUSKAL -> kruskal.setText("Kruskal: distancia mínima total pendiente");
        }
    }

    /**
     * Crea una etiqueta alineada a la izquierda.
     *
     * @param texto texto inicial de la etiqueta
     * @return etiqueta configurada
     */
    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    /**
     * Actualiza el indicador de Dijkstra tras ejecutarlo.
     *
     * @param origen              ciudad desde la que se calculó
     * @param ciudadesAlcanzadas  cantidad de rutas calculadas
     */
    public void actualizarDijkstra(String origen, int ciudadesAlcanzadas) {
        distancias.setText("Dijkstra desde " + origen + ": " + ciudadesAlcanzadas + " rutas calculadas");
    }

    /**
     * Actualiza el indicador de BFS tras ejecutarlo.
     *
     * @param origen             ciudad desde la que se recorrió
     * @param ciudadesVisitadas  cantidad de ciudades alcanzadas
     */
    public void actualizarBFS(String origen, int ciudadesVisitadas) {
        niveles.setText("BFS desde " + origen + ": " + ciudadesVisitadas + " ciudades alcanzadas");
    }

    /**
     * Actualiza el indicador de Kruskal tras ejecutarlo.
     *
     * @param totalKm distancia mínima total de la red resultante
     */
    public void actualizarKruskal(double totalKm) {
        kruskal.setText("Kruskal: red mínima total = " + (int) totalKm + " km");
    }

    /**
     * Actualiza el indicador de DFS tras ejecutarlo.
     *
     * @param origen             ciudad desde la que se recorrió
     * @param ciudadesVisitadas  cantidad de ciudades exploradas
     */
    public void actualizarDFS(String origen, int ciudadesVisitadas) {
        dfs.setText("DFS desde " + origen + ": " + ciudadesVisitadas + " ciudades exploradas");
    }
}

