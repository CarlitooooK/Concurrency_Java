package com.mycompany.proyectopcyp;

import java.util.List;
import java.util.Random;

public class GeneradorClienteSemaforo implements Runnable {
    private final BarberiaSemaforo barberia;
    private final List<Cliente> clientes;
    private final PanelBarbero panel;
    private final Random random = new Random();

    public GeneradorClienteSemaforo(BarberiaSemaforo barberia, List<Cliente> clientes, PanelBarbero panel) {
        this.barberia = barberia;
        this.clientes = clientes;
        this.panel = panel;
    }

    @Override
    public void run() {
        int id = 1;
        try {
            while (true) {
                Cliente cliente = new Cliente(id++, null); // Barberia no se usa directamente
                clientes.add(cliente);
                new Thread(() -> {
                    try {
                        if (barberia.clienteLlega(cliente)) {
                            cliente.esperarCorte();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();

                panel.repaint();
                Thread.sleep(random.nextInt(1500) + 800); // genera clientes aleatoriamente
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
