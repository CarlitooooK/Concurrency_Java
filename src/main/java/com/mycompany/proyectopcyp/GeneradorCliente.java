package com.mycompany.proyectopcyp;

import java.util.List;
import java.util.Random;

public class GeneradorCliente implements Runnable {
    private final Barberia barberia;
    private final List<Cliente> clientes;
    private final PanelBarbero panel;
    private final Random random = new Random();
    private int proximoIdCliente = 1;

    public GeneradorCliente(Barberia barberia, List<Cliente> clientes, PanelBarbero panel) {
        this.barberia = barberia;
        this.clientes = clientes;
        this.panel = panel;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(random.nextInt(4000) + 2000);
                
                Cliente nuevoCliente = new Cliente(proximoIdCliente++, barberia);
                synchronized (clientes) {
                    clientes.add(nuevoCliente);
                }
                
                new Thread(nuevoCliente, nuevoCliente.getNombre()).start();
                panel.repaint();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}