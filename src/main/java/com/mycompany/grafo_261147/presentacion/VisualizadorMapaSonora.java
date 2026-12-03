/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import com.mycompany.grafo_261147.Grafo;
import java.awt.BorderLayout;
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
        botones.setAlEjecutar(informacion::actualizar);
        botones.setAlExplicar(informacion::mostrarExplicacion);

        JLabel estado = new JLabel(SIN_SELECCION);
        estado.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        panel.setSeleccionListener(seleccion ->
                estado.setText(seleccion == null ? SIN_SELECCION : seleccion.descripcion()));

        PanelMapaConInformacion mapaConInformacion =
                new PanelMapaConInformacion(panel, informacion);

        add(botones, BorderLayout.NORTH);
        add(mapaConInformacion, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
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
