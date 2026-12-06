/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

/**
 * Panel superior con los botones de los algoritmos. Valida la selección
 * necesaria, envía la explicación al panel informativo del mapa y avisa a los
 * listeners para actualizar los resultados. El botón pulsado queda marcado con
 * un color ámbar para que se vea qué operación se ejecutó.
 *
 * @author EdgarUrias
 */
public class PanelBotonesAlgoritmos extends JPanel {

    /** Algoritmos disponibles en la barra superior. */
    public enum Operacion {
        /** Camino más corto desde una ciudad. */
        DIJKSTRA("Dijkstra"),
        /** Recorrido por niveles desde una ciudad. */
        BFS("BFS"),
        /** Recorrido en profundidad desde una ciudad. */
        DFS("DFS"),
        /** Red de carreteras de menor costo total. */
        KRUSKAL("Kruskal");

        private final String etiqueta;

        /**
         * Crea una operación con su texto para el botón.
         *
         * @param etiqueta texto mostrado en el botón
         */
        Operacion(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        /**
         * Devuelve el texto del botón.
         *
         * @return etiqueta de la operación
         */
        public String getEtiqueta() {
            return etiqueta;
        }
    }

    /**
     * Callback que se avisa después de pulsar un botón válidamente.
     */
    public interface AlEjecutar {

        /**
         * Se llama cuando se pulsa un botón.
         *
         * @param operación algoritmo pulsado
         * @param seleccion ciudad seleccionada, o {@code null} si no la hay o
         *                  si no se requiere (Kruskal)
         */
        void alEjecutar(Operacion operación, PanelMapaSonora.Seleccion seleccion);
    }

    private static final Color COLOR_CABECERA = new Color(0x2F7AE2);
    private static final Color COLOR_BOTON = Color.WHITE;
    private static final Color COLOR_BOTON_ACTIVO = new Color(0xFFC857);
    private static final Color COLOR_TEXTO_BOTON = new Color(0x203A66);

    private final Supplier<PanelMapaSonora.Seleccion> seleccionActual;
    private AlEjecutar alEjecutar;
    private Consumer<String> alExplicar;
    private JButton botonActivo;

    /**
     * Crea el panel de botones.
     *
     * @param seleccionActual proveedor de la selección actual del mapa
     * @throws NullPointerException si el proveedor es {@code null}
     */
    public PanelBotonesAlgoritmos(Supplier<PanelMapaSonora.Seleccion> seleccionActual) {
        this.seleccionActual = Objects.requireNonNull(
                seleccionActual, "El proveedor de selección no puede ser null");

        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        setBackground(COLOR_CABECERA);

        TitledBorder titulo = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1), "Algoritmos");
        titulo.setTitleColor(Color.WHITE);
        titulo.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
        setBorder(titulo);

        for (Operacion operacion : Operacion.values()) {
            add(crearBoton(operacion));
        }
    }

    /**
     * Registra el callback que actualiza la zona de resultados.
     *
     * @param listener callback a registrar, o {@code null} para quitarlo
     */
    public void setAlEjecutar(AlEjecutar listener) {
        alEjecutar = listener;
    }

    /**
     * Registra el receptor del texto informativo o de error.
     *
     * @param listener receptor del texto, o {@code null} para quitarlo
     */
    public void setAlExplicar(Consumer<String> listener) {
        alExplicar = listener;
    }

    /**
     * Crea el botón de una operación.
     *
     * @param operacion algoritmo representado por el botón
     * @return botón configurado
     */
    private JButton crearBoton(Operacion operacion) {
        JButton boton = new JButton(operacion.getEtiqueta());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBackground(COLOR_BOTON);
        boton.setForeground(COLOR_TEXTO_BOTON);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.addActionListener(evento -> {
            marcarBoton(boton);
            alPulsar(operacion);
        });
        return boton;
    }

    /**
     * Marca el botón pulsado con el color activo y devuelve el anterior a blanco.
     *
     * @param boton botón que acaba de pulsarse
     */
    private void marcarBoton(JButton boton) {
        if (botonActivo != null) {
            botonActivo.setBackground(COLOR_BOTON);
            botonActivo.setForeground(COLOR_TEXTO_BOTON);
        }
        botonActivo = boton;
        botonActivo.setBackground(COLOR_BOTON_ACTIVO);
        botonActivo.setForeground(new Color(0x1B2A41));
    }

    /**
     * Valida la selección, envía el texto informativo y notifica al listener.
     *
     * @param operacion algoritmo pulsado
     */
    private void alPulsar(Operacion operacion) {
        PanelMapaSonora.Seleccion seleccion = seleccionActual.get();

        if (requiereCiudad(operacion) && !esCiudad(seleccion)) {
            avisarExplicacion("Error: selecciona una ciudad en el mapa antes de ejecutar "
                    + operacion.getEtiqueta() + ".");
            notificar(operacion, null);
            return;
        }

        avisarExplicacion(ExplicacionesAlgoritmos.texto(operacion, seleccion));
        notificar(operacion, seleccion);
    }

    /**
     * Envía el texto al panel informativo registrado, si lo hay.
     *
     * @param texto explicación o mensaje de error
     */
    private void avisarExplicacion(String texto) {
        if (alExplicar != null) {
            alExplicar.accept(texto);
        }
    }

    /**
     * Indica si el algoritmo necesita una ciudad seleccionada.
     *
     * @param operacion algoritmo que se desea ejecutar
     * @return {@code true} para Dijkstra y BFS
     */
    private boolean requiereCiudad(Operacion operacion) {
        return operacion == Operacion.DIJKSTRA
                || operacion == Operacion.BFS
                || operacion == Operacion.DFS;
    }

    /**
     * Indica si la selección actual corresponde a una ciudad.
     *
     * @param seleccion selección que se desea comprobar
     * @return {@code true} si es un vértice
     */
    private boolean esCiudad(PanelMapaSonora.Seleccion seleccion) {
        return seleccion != null && seleccion.tipo() == PanelMapaSonora.TipoElemento.VERTICE;
    }

    /**
     * Avisa al listener registrado, si lo hay.
     *
     * @param operacion algoritmo pulsado
     * @param seleccion selección válida, o {@code null}
     */
    private void notificar(Operacion operacion, PanelMapaSonora.Seleccion seleccion) {
        if (alEjecutar != null) {
            alEjecutar.alEjecutar(operacion, seleccion);
        }
    }
}
