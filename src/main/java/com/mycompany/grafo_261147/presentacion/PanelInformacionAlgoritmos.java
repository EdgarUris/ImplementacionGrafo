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
 * Panel que se coloca sobre la esquina inferior izquierda del mapa. Muestra la
 * explicación del algoritmo pulsado y los indicadores de resultados, en lugar
 * de ventanas emergentes.
 *
 * @author EdgarUrias
 */
public class PanelInformacionAlgoritmos extends JPanel {

    private static final int ANCHO = 400;
    private static final int ALTO = 250;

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
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(120, 140, 170)),
                "Información y resultados"));
        setBackground(new Color(255, 255, 255, 245));
        setOpaque(true);
        setPreferredSize(new Dimension(ANCHO, ALTO));

        explicacion = new JTextArea(
                "Selecciona una ciudad y pulsa un botón para ver la explicación.", 5, 40);
        explicacion.setEditable(false);
        explicacion.setLineWrap(true);
        explicacion.setWrapStyleWord(true);
        explicacion.setBackground(new Color(255, 255, 255, 245));
        explicacion.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JScrollPane areaConDesplazamiento = new JScrollPane(explicacion);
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

    public void actualizarDijkstra(String origen, int ciudadesAlcanzadas) {
        distancias.setText("Dijkstra desde " + origen + ": " + ciudadesAlcanzadas + " rutas calculadas");
    }

    public void actualizarBFS(String origen, int ciudadesVisitadas) {
        niveles.setText("BFS desde " + origen + ": " + ciudadesVisitadas + " ciudades alcanzadas");
    }

    public void actualizarKruskal(double totalKm) {
        kruskal.setText("Kruskal: red mínima total = " + (int) totalKm + " km");
    }

    public void actualizarDFS(String origen, int ciudadesVisitadas) {
        dfs.setText("DFS desde " + origen + ": " + ciudadesVisitadas + " ciudades exploradas");
    }
}

