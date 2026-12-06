/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import com.mycompany.grafo_261147.presentacion.PanelBotonesAlgoritmos.Operacion;
import com.mycompany.grafo_261147.presentacion.PanelMapaSonora.Seleccion;

/**
 * Textos explicativos que se muestran al pulsar cada botón de algoritmo.
 *
 * Los textos describen la utilidad de los métodos en el contexto de
 * ciudades y carreteras, y adelantan qué indicador aparecerá en la parte
 * inferior izquierda cuando los algoritmos estén implementados.
 *
 * @author EdgarUrias
 */
public final class ExplicacionesAlgoritmos {

    /**
     * Constructor privado: esta clase solo agrupa textos estáticos.
     */
    private ExplicacionesAlgoritmos() {
    }

    /**
     * Devuelve la explicación correspondiente a una operación.
     *
     * @param operacion algoritmo pulsado
     * @param seleccion ciudad seleccionada, o {@code null} si no hay ninguna
     * @return texto para mostrar en el cuadro informativo
     */
    public static String texto(Operacion operacion, Seleccion seleccion) {
        return switch (operacion) {
            case DIJKSTRA -> dijkstra(seleccion);
            case BFS -> bfs(seleccion);
            case DFS -> dfs(seleccion);
            case KRUSKAL -> kruskal();
        };
    }

    /**
     * Explicación del algoritmo de Dijkstra.
     *
     * @param seleccion ciudad desde la que se ejecutaría
     * @return texto explicativo
     */
    private static String dijkstra(Seleccion seleccion) {
        return "Dijkstra calcula la distancia mínima por carretera desde la ciudad "
                + "seleccionada (" + seleccion.vertice() + ") hasta cada ciudad del mapa.\n\n"
                + "Es útil para responder, por ejemplo, cuál es la ruta más corta en "
                + "kilómetros entre dos ciudades o qué tan lejos está cada pueblo "
                + "desde un punto de partida.\n\n"
                + "Cuando se implemente, la parte inferior izquierda mostrará las "
                + "distancias (km) y los predecesores de cada camino.\n\n"
                + "Estado: pendiente de implementar.";
    }

    /**
     * Explicación de la búsqueda en anchura.
     *
     * @param seleccion ciudad desde la que se ejecutaría
     * @return texto explicativo
     */
    private static String bfs(Seleccion seleccion) {
        return "BFS (búsqueda en anchura) recorre las carreteras por niveles desde "
                + seleccion.vertice() + ":\n"
                + "  • Nivel 1: ciudades unidas por una sola carretera.\n"
                + "  • Nivel 2: ciudades a dos carreteras de distancia, y así sucesivamente.\n\n"
                + "Sirve para saber cuántos trayectos separan dos ciudades, sin importar "
                + "los kilómetros, y para detectar qué zonas se alcanzan con pocos enlaces.\n\n"
                + "Cuando se implemente, la parte inferior izquierda mostrará los "
                + "niveles de cada ciudad.\n\n"
                + "Estado: pendiente de implementar.";
    }

    /**
     * Explicación de la búsqueda en profundidad.
     *
     * @param seleccion ciudad desde la que se ejecutaría
     * @return texto explicativo
     */
    private static String dfs(Seleccion seleccion) {
        return "DFS (búsqueda en profundidad) explora una ruta de carreteras "
                + "avanzando lo más lejos posible desde " + seleccion.vertice()
                + " antes de retroceder.\n\n"
                + "En el mapa se muestran las carreteras seguidas y el orden (1, 2...) "
                + "en que se visita cada ciudad.";
    }

    /**
     * Explicación del algoritmo de Kruskal.
     *
     * @return texto explicativo
     */
    private static String kruskal() {
        return "Kruskal construye la red de carreteras de menor costo total que "
                + "conecta todas las ciudades sin formar ciclos (árbol de expansión "
                + "mínima).\n\n"
                + "En un mapa ayuda a decidir qué carreteras conviene mantener o "
                + "pavimentar para unir todo el estado con la menor distancia posible.\n\n"
                + "Cuando se implemente, se resaltarán esas aristas y la parte inferior "
                + "izquierda mostrará la distancia mínima total.\n\n"
                + "Estado: pendiente de implementar.";
    }
}
