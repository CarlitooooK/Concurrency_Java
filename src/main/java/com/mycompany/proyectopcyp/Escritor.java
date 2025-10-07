package com.mycompany.proyectopcyp;

import java.util.Random;

public class Escritor implements Runnable {
    private final int id;
    private final Pizarra pizarra;
    private final PanelLectoresEscritores panel;
    private final boolean esSeguro;
    private volatile EstadoLectorEscritor estado = EstadoLectorEscritor.ESPERANDO;
    private final String[] mensajes = {"HOLA MUNDO", "CONCURRENCIA", "MARIANO LARIOS", "MUTEX"};

    public Escritor(int id, Pizarra pizarra, PanelLectoresEscritores panel, boolean esSeguro) {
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
                Thread.sleep(new Random().nextInt(5000) + 2000); // Espera antes de escribir

                if (esSeguro) {
                    pizarra.empezarEscribir();
                }

                estado = EstadoLectorEscritor.ESCRIBIENDO;
                panel.repaint();
                
                // Simula escribir letra por letra para hacer visible la condición de carrera
                String mensaje = mensajes[new Random().nextInt(mensajes.length)];
                
                StringBuilder textoActual = new StringBuilder();
                for (char c : mensaje.toCharArray()) {
                    textoActual.append(c);
                    pizarra.setTexto(textoActual.toString());
                    panel.repaint();
                    Thread.sleep(100);
                }
                Thread.sleep(500);

                if (esSeguro) {
                    pizarra.terminarEscribir();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}