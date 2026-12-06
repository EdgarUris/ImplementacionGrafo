/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import com.mycompany.grafo_261147.Arista;
import com.mycompany.grafo_261147.Grafo;
import com.mycompany.grafo_261147.ResultadoCaminos;
import com.mycompany.grafo_261147.presentacion.PanelBotonesAlgoritmos.Operacion;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Ventana que muestra el mapa de Sonora con el grafo de ciudades dibujado
 * sobre él. Incluye un panel superior con los botones de los algoritmos, una
 * barra de estado con el elemento seleccionado y un panel informativo
 * superpuesto en la esquina inferior izquierda del mapa.
 *
 * @author EdgarUrias
 */
public class VisualizadorMapaSonora extends JFrame {

    private static final String SIN_SELECCION =
            "Haz clic en una ciudad o en una carretera";

    /**
     * Crea la ventana con el grafo ya definido en {@link DatosSonora}.
     */
    public VisualizadorMapaSonora() {
        super("Mapa de Sonora");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Grafo<String> grafo = DatosSonora.crearGrafo();
        PanelMapaSonora panel = new PanelMapaSonora(grafo);
        PanelInformacionAlgoritmos informacion = new PanelInformacionAlgoritmos();

        PanelBotonesAlgoritmos botones =
                new PanelBotonesAlgoritmos(panel::getSeleccion);
        botones.setAlEjecutar((operacion, seleccion) -> {
            if (operacion != Operacion.KRUSKAL && seleccion == null) {
                panel.limpiarResultados();
                return;
            }

            switch (operacion) {
                case DIJKSTRA -> {
                    String origen = seleccion.vertice();
                    ResultadoCaminos<String> res = grafo.dijkstra(origen);
                    List<String> vertices = grafo.obtenerVertices();
                    Map<String, String> badges = new HashMap<>();
                    StringBuilder detalle = new StringBuilder("Distancias mínimas desde " + origen + ":\n");

                    for (int i = 0; i < vertices.size(); i++) {
                        String ciudad = vertices.get(i);
                        double d = res.getDistancias().get(i);
                        String txt = (d == Double.MAX_VALUE) ? "∞" : ((int) d) + " km";
                        badges.put(ciudad, txt);
                        detalle.append("• ").append(ciudad).append(": ").append(txt).append("\n");
                    }
                    panel.mostrarResultadoAlgoritmo(List.of(), badges);
                    informacion.mostrarExplicacion(detalle.toString());
                    informacion.actualizarDijkstra(origen, vertices.size());
                }
                case BFS -> {
                    String origen = seleccion.vertice();
                    Map<String, Integer> niveles = grafo.bfsConNiveles(origen);
                    Map<String, String> badges = new HashMap<>();
                    StringBuilder detalle = new StringBuilder("Recorrido BFS por niveles desde " + origen + ":\n");

                    niveles.forEach((ciudad, nivel) -> {
                        badges.put(ciudad, "N" + nivel);
                        detalle.append("• Nivel ").append(nivel).append(": ").append(ciudad).append("\n");
                    });
                    panel.mostrarResultadoAlgoritmo(List.of(), badges);
                    informacion.mostrarExplicacion(detalle.toString());
                    informacion.actualizarBFS(origen, niveles.size());
                }
                case DFS -> {
                    String origen = seleccion.vertice();
                    Grafo.ResultadoDFS<String> res = grafo.dfsDesde(origen);
                    Map<String, String> badges = new HashMap<>();
                    StringBuilder detalle = new StringBuilder("Recorrido DFS desde " + origen + ":\n");

                    List<String> orden = res.ordenVisita();
                    for (int i = 0; i < orden.size(); i++) {
                        String ciudad = orden.get(i);
                        badges.put(ciudad, "#" + (i + 1));
                        detalle.append(i + 1).append(". ").append(ciudad).append("\n");
                    }
                    panel.mostrarResultadoAlgoritmo(res.aristasRecorrido(), badges);
                    informacion.mostrarExplicacion(detalle.toString());
                    informacion.actualizarDFS(origen, orden.size());
                }
                case KRUSKAL -> {
                    List<Arista<String>> mst = grafo.kruskal();
                    double totalKm = mst.stream().mapToDouble(Arista::peso).sum();
                    StringBuilder detalle = new StringBuilder("Red mínima (Kruskal) — Total: " + (int) totalKm + " km\n");
                    for (Arista<String> a : mst) {
                        detalle.append("• ").append(a.origen()).append(" ↔ ").append(a.destino())
                            .append(" (").append((int) a.peso()).append(" km)\n");
                    }
                    panel.mostrarResultadoAlgoritmo(mst, Map.of());
                    informacion.mostrarExplicacion(detalle.toString());
                    informacion.actualizarKruskal(totalKm);
                }
            }
        });
        botones.setAlExplicar(informacion::mostrarExplicacion);

        JLabel estado = new JLabel(SIN_SELECCION);
        estado.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        panel.setSeleccionListener(seleccion ->
                estado.setText(seleccion == null ? SIN_SELECCION : seleccion.descripcion()));

        informacion.setPreferredSize(new Dimension(360, 0));

        add(botones, BorderLayout.NORTH);
        add(informacion, BorderLayout.WEST);
        add(panel, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);informacion.setPreferredSize(new Dimension(360, 0));

        add(botones, BorderLayout.NORTH);
        add(informacion, BorderLayout.WEST);
        add(panel, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * Abre la ventana del mapa en el hilo de eventos de Swing.
     */
    public static void mostrar() {
        SwingUtilities.invokeLater(() -> new VisualizadorMapaSonora().setVisible(true));
    }

    /**
     * Punto de entrada de prueba: muestra el mapa de Sonora.
     *
     * @param args argumentos de la línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        mostrar();
    }
}

