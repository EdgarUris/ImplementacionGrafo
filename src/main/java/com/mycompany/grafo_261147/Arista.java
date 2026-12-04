/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147;

/**
 * Arista de un grafo, con sus vértices de origen y destino y el peso que los
 * conecta.
 *
 * @param <T> tipo de dato almacenado en los vértices
 * @param origen  vértice de origen
 * @param destino vértice de destino
 * @param peso    peso de la arista
 * @author EdgarUrias
 */
public record Arista<T>(T origen, T destino, double peso) {

    /**
     * Representación textual de la arista.
     *
     * @return cadena con origen, destino y peso
     */
    @Override
    public String toString() {
        return "Arista{" + origen + " -> " + destino + ", peso=" + peso + "}";
    }
}
