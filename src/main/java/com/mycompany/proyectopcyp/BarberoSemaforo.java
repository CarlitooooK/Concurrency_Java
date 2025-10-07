package com.mycompany.proyectopcyp;

import java.util.Random;

public class BarberoSemaforo implements Runnable {
    private final BarberiaSemaforo barberia;
    private final PanelBarbero panel;
    private final Random random = new Random();
    private volatile EstadoBarberia estado = EstadoBarberia.DURMIENDO;

    public BarberoSemaforo(BarberiaSemaforo barberia, PanelBarbero panel) {
        this.barberia = barberia;
        this.panel = panel;
    }

    public EstadoBarberia getEstado() {
        return estado;
    }

    @Override
    public void run() {
        try {
            while (true) {
                estado = EstadoBarberia.DURMIENDO;
                panel.setEstadoBarbero(estado);
                panel.repaint();

                Cliente cliente = barberia.atenderCliente();
                if (cliente != null) {
                    estado = EstadoBarberia.CORTANDO;
                    cliente.setEstado(EstadoBarberia.EN_SILLA);
                    panel.repaint();

                    // Simula tiempo de corte
                    Thread.sleep(random.nextInt(3000) + 2000);

                    cliente.corteTerminado();
                    cliente.setEstado(EstadoBarberia.SE_VA);
                    panel.repaint();

                    System.out.println(cliente.getNombre() + " terminó su corte.");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
