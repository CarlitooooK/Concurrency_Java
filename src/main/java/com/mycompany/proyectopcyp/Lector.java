package com.mycompany.proyectopcyp;

import java.util.Random;

public class Lector implements Runnable {
    private final int id;
    private final Pizarra pizarra;
    private final PanelLectoresEscritores panel;
    private final boolean esSeguro;
    private volatile EstadoLectorEscritor estado = EstadoLectorEscritor.ESPERANDO;

    public Lector(int id, Pizarra pizarra, PanelLectoresEscritores panel, boolean esSeguro) {
        this.id = id;
        this.pizarra = pizarra;
        this.panel = panel;
        this.esSeguro = esSeguro;
    }
    
    public EstadoLectorEscritor getEstado() { return estado; }

    @Override
    public void run() {
        try {
            while (true) {
                estado = EstadoLectorEscritor.ESPERANDO;
                panel.repaint();
                Thread.sleep(new Random().nextInt(4000) + 1000); // Espera antes de leer

                if (esSeguro) {
                    pizarra.empezarLeer();
                }

                estado = EstadoLectorEscritor.LEYENDO;
                panel.repaint();
                Thread.sleep(new Random().nextInt(1000) + 500); // Tiempo de lectura

                if (esSeguro) {
                    pizarra.terminarLeer();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}