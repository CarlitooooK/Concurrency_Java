package com.mycompany.proyectopcyp;

import java.util.Random;

public class AyudanteSeguro implements Runnable {
    private final PlanchaSegura plancha;
    private final PanelTacos panel;
    private final Random random = new Random();
    private final IngredienteTaco[] todosLosIngredientes = {IngredienteTaco.TORTILLA, IngredienteTaco.CARNE, IngredienteTaco.SALSA};

    public AyudanteSeguro(PlanchaSegura plancha, PanelTacos panel) {
        this.plancha = plancha;
        this.panel = panel;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int idx1 = random.nextInt(3);
                int idx2;
                do {
                    idx2 = random.nextInt(3);
                } while (idx1 == idx2);

                // Este método se bloquea hasta que la plancha esté libre
                plancha.ponerIngredientes(todosLosIngredientes[idx1], todosLosIngredientes[idx2]);
                panel.repaint();
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}