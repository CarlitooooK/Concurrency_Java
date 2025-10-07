package com.mycompany.proyectopcyp;

import java.util.Random;

public class GeneradorClienteInseguro implements Runnable {
    private final BarberiaSinMutex barberia;
    private final PanelBarbero panel;
    private final Random random = new Random();

    public GeneradorClienteInseguro(BarberiaSinMutex barberia, PanelBarbero panel) {
        this.barberia = barberia;
        this.panel = panel;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(random.nextInt(1500) + 500);
                
                if (barberia.haySillasLibres()) {
                    barberia.clienteSeSienta();
                    // Despierta al barbero si está durmiendo
                    if (barberia.barberoDurmiendo) {
                        barberia.barberoDurmiendo = false;
                    }
                    panel.repaint();
                } else {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}