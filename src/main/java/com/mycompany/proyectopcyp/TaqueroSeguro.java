package com.mycompany.proyectopcyp;

import java.util.EnumSet;
import java.util.Random;

public class TaqueroSeguro implements Runnable {
    private final IngredienteTaco miIngrediente;
    private final PlanchaSegura plancha;
    private final PanelTacos panel;
    private volatile EstadoTaquero estado = EstadoTaquero.ESPERANDO;
    private final Random random = new Random();

    public TaqueroSeguro(IngredienteTaco miIngrediente, PlanchaSegura plancha, PanelTacos panel) {
        this.miIngrediente = miIngrediente;
        this.plancha = plancha;
        this.panel = panel;
    }

    public EstadoTaquero getEstado() { 
        return estado; 
    }
    public IngredienteTaco getMiIngrediente() { 
        return miIngrediente; 
    }

    @Override
    public void run() {
        try {
            while (true) {
                estado = EstadoTaquero.ESPERANDO;
                panel.repaint();
                
                EnumSet<IngredienteTaco> ingredientesFaltantes = EnumSet.complementOf(EnumSet.of(miIngrediente, IngredienteTaco.NADA));
                IngredienteTaco[] faltantes = ingredientesFaltantes.toArray(new IngredienteTaco[0]);

                // Este método bloqueará al hilo hasta que los ingredientes correctos estén disponibles
                plancha.tomarIngredientes(faltantes[0], faltantes[1]);
                
                estado = EstadoTaquero.PREPARANDO;
                panel.repaint();
                Thread.sleep(random.nextInt(1000) + 500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}