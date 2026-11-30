/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import com.mycompany.grafo_261147.Grafo;
import java.awt.Point;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Datos del mapa de Sonora: ciudades, coordenadas sobre la imagen y distancias
 * entre ellas. Es la única fuente de verdad usada por la vista, de modo que el
 * grafo y su representación visual siempre coinciden.
 *
 * <p>Las coordenadas están en píxeles de la imagen original
 * {@code resources/images/mapaSonora.png} (713 x 742).</p>
 *
 * @author EdgarUrias
 */
public final class DatosSonora {

    private static final Map<String, Point> UBICACIONES = new LinkedHashMap<>();

    static {
        UBICACIONES.put("San Luis Río Colorado", new Point(64, 30));
        UBICACIONES.put("Puerto Peñasco", new Point(188, 159));
        UBICACIONES.put("Heroica Caborca", new Point(320, 230));
        UBICACIONES.put("Magdalena de Kino", new Point(450, 216));
        UBICACIONES.put("Heroica Nogales", new Point(442, 163));
        UBICACIONES.put("Cananea", new Point(507, 198));
        UBICACIONES.put("Agua Prieta", new Point(581, 162));
        UBICACIONES.put("Hermosillo", new Point(440, 414));
        UBICACIONES.put("Heroica Guaymas", new Point(443, 545));
        UBICACIONES.put("Ciudad Obregón", new Point(543, 595));
        UBICACIONES.put("Navojoa", new Point(589, 640));
        UBICACIONES.put("Pueblo Yaqui", new Point(534, 606));
        UBICACIONES.put("Nacozari", new Point(568, 253));
        UBICACIONES.put("Álamos", new Point(641, 643));
    }

    /**
     * Constructor privado: esta clase solo agrupa datos estáticos.
     */
    private DatosSonora() {
    }

    /**
     * Crea el grafo no dirigido y ponderado de las ciudades de Sonora. El peso
     * de cada arista es la distancia en kilómetros.
     *
     * @return grafo listo para ser visualizado
     */
    public static Grafo<String> crearGrafo() {
        Grafo<String> grafo = new Grafo<>(false, true);

        for (String ciudad : UBICACIONES.keySet()) {
            grafo.insertarVertice(ciudad);
        }

        conectar(grafo, "San Luis Río Colorado", "Puerto Peñasco", 230);
        conectar(grafo, "Puerto Peñasco", "Heroica Caborca", 175);
        conectar(grafo, "Heroica Caborca", "Magdalena de Kino", 122);
        conectar(grafo, "Magdalena de Kino", "Heroica Nogales", 87);
        conectar(grafo, "Heroica Nogales", "Cananea", 103);
        conectar(grafo, "Cananea", "Agua Prieta", 84);
        conectar(grafo, "Magdalena de Kino", "Hermosillo", 190);
        conectar(grafo, "Hermosillo", "Heroica Guaymas", 135);
        conectar(grafo, "Heroica Guaymas", "Ciudad Obregón", 128);
        conectar(grafo, "Ciudad Obregón", "Navojoa", 68);
        conectar(grafo, "Navojoa", "Álamos", 53);
        conectar(grafo, "San Luis Río Colorado", "Heroica Caborca", 315);
        conectar(grafo, "Cananea", "Hermosillo", 285);
        conectar(grafo, "Hermosillo", "Ciudad Obregón", 252);
        conectar(grafo, "Ciudad Obregón", "Álamos", 115);
        conectar(grafo, "Ciudad Obregón", "Pueblo Yaqui", 35);
        conectar(grafo, "Agua Prieta", "Nacozari", 110);
        conectar(grafo, "Nacozari", "Hermosillo", 250);

        return grafo;
    }

    /**
     * Devuelve una copia de la coordenada de una ciudad sobre la imagen.
     *
     * @param ciudad nombre del vértice
     * @return coordenada en píxeles de la imagen original
     * @throws IllegalArgumentException si la ciudad no tiene coordenadas
     */
    public static Point ubicacion(String ciudad) {
        Point punto = UBICACIONES.get(ciudad);
        if (punto == null) {
            throw new IllegalArgumentException("No hay coordenadas para la ciudad " + ciudad);
        }
        return new Point(punto);
    }

    /**
     * Indica si existe una coordenada para la ciudad indicada.
     *
     * @param ciudad nombre de la ciudad
     * @return {@code true} si la ciudad está en el mapa
     */
    public static boolean existeUbicacion(String ciudad) {
        return UBICACIONES.containsKey(ciudad);
    }

    /**
     * Comprueba que cada vértice del grafo tenga coordenadas y que cada ciudad
     * del mapa esté en el grafo.
     *
     * @param grafo grafo que se desea verificar
     * @throws NullPointerException si {@code grafo} es {@code null}
     * @throws IllegalStateException si el grafo y el mapa no están sincronizados
     */
    public static void verificarSincronizacion(Grafo<String> grafo) {
        if (grafo == null) {
            throw new NullPointerException("El grafo no puede ser null");
        }
        for (String ciudad : grafo.obtenerVertices()) {
            if (!existeUbicacion(ciudad)) {
                throw new IllegalStateException(
                        "El vértice " + ciudad + " no tiene coordenadas en el mapa");
            }
        }
        for (String ciudad : UBICACIONES.keySet()) {
            if (!grafo.existeVertice(ciudad)) {
                throw new IllegalStateException(
                        "La ciudad " + ciudad + " está en el mapa pero no en el grafo");
            }
        }
    }

    /**
     * Agrega una arista ponderada al grafo de prueba.
     *
     * @param grafo   grafo sobre el que se agrega la arista
     * @param origen  ciudad de origen
     * @param destino ciudad de destino
     * @param peso    distancia en kilómetros
     */
    private static void conectar(Grafo<String> grafo, String origen, String destino, double peso) {
        grafo.insertarArista(origen, destino, peso);
    }
}
