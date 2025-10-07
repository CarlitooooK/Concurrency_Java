package com.mycompany.proyectopcyp;

import java.util.Random;

public class BarberoInseguro implements Runnable {
    private final BarberiaSinMutex barberia;
    private final PanelBarbero panel;
    private final Random random = new Random();

    public BarberoInseguro(BarberiaSinMutex barberia, PanelBarbero panel) {
        this.barberia = barberia;
        this.panel = panel;
    }

    @Override
    public void run() {
        try {
            while (true) {
                if (barberia.hayClientesEsperando()) {
                    // Si hay clientes, atiende a uno
                    barberia.atenderProximoCliente();
                    panel.setEstadoBarbero(EstadoBarberia.CORTANDO);
                    panel.repaint();
                    Thread.sleep(random.nextInt(2000) + 1000); 
                } else {
                    // Si no hay clientes, se duerme
                    barberia.barberoDurmiendo = true;
                    panel.setEstadoBarbero(EstadoBarberia.DURMIENDO);
                    panel.repaint();
                    // El barbero se queda aquí
                    while (barberia.barberoDurmiendo) {
                        Thread.sleep(100);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}