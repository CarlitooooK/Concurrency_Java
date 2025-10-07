package com.mycompany.proyectopcyp;

import java.util.Random;

public class Barbero implements Runnable {
    private final Barberia barberia;
    private final PanelBarbero panel;
    private volatile EstadoBarberia estado;
    private final Random random = new Random();

    public Barbero(Barberia barberia, PanelBarbero panel) {
        this.barberia = barberia;
        this.panel = panel;
        this.estado = EstadoBarberia.DURMIENDO;
    }

    public EstadoBarberia getEstado() {
        return estado;
    }

    @Override
    public void run() {
        try {
            while (true) {
                this.estado = EstadoBarberia.DURMIENDO;
                panel.repaint();
                
                Cliente cliente = barberia.atenderCliente();
                
                cliente.setEstado(EstadoBarberia.EN_SILLA);
                this.estado = EstadoBarberia.CORTANDO;
                panel.repaint();
                
                Thread.sleep(random.nextInt(3000) + 2000); 
                
                cliente.corteTerminado();
                cliente.setEstado(EstadoBarberia.SE_VA);
                
                panel.repaint(); 
                Thread.sleep(500); 
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}