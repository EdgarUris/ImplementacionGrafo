/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.grafo_261147.presentacion;

import java.awt.Dimension;
import javax.swing.JPanel;

/**
 * Contenedor que coloca el mapa a tamaño completo y superpone el panel de
 * información en su esquina inferior izquierda.
 *
 * @author EdgarUrias
 */
public class PanelMapaConInformacion extends JPanel {

    private final PanelMapaSonora mapa;
    private final PanelInformacionAlgoritmos informacion;

    /**
     * Crea el contenedor con el mapa y el panel informativo.
     *
     * @param mapa        panel del mapa, que ocupa todo el contenedor
     * @param informacion panel que se coloca en la esquina inferior izquierda
     * @throws NullPointerException si alguno de los paneles es {@code null}
     */
    public PanelMapaConInformacion(PanelMapaSonora mapa,
            PanelInformacionAlgoritmos informacion) {
        if (mapa == null || informacion == null) {
            throw new NullPointerException("Los paneles no pueden ser null");
        }
        this.mapa = mapa;
        this.informacion = informacion;

        setLayout(null);
        add(mapa);
        add(informacion);
    }

    /**
     * Devuelve el panel del mapa.
     *
     * @return mapa contenido
     */
    public PanelMapaSonora getMapa() {
        return mapa;
    }

    /**
     * Devuelve el panel informativo superpuesto.
     *
     * @return panel de información y resultados
     */
    public PanelInformacionAlgoritmos getInformacion() {
        return informacion;
    }

    /**
     * El tamaño preferido es el del mapa, sin importar el panel superpuesto.
     *
     * @return tamaño preferido del mapa
     */
    @Override
    public Dimension getPreferredSize() {
        return mapa.getPreferredSize();
    }

    /**
     * Ajusta el mapa a todo el contenedor y coloca la información abajo a la
     * izquierda con un margen.
     */
    @Override
    public void doLayout() {
        int ancho = getWidth();
        int alto = getHeight();
        mapa.setBounds(0, 0, ancho, alto);

        Dimension tamano = informacion.getPreferredSize();
        int x = 12;
        int y = alto - tamano.height - 12;
        informacion.setBounds(x, Math.max(0, y), tamano.width, tamano.height);
    }
}
