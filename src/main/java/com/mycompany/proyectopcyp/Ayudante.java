package com.mycompany.proyectopcyp;

import java.util.Random;

public class Ayudante implements Runnable {
    private final Plancha plancha;
    private final PanelTacos panel;
    private final Random random = new Random();
    private final IngredienteTaco[] todosLosIngredientes = {IngredienteTaco.TORTILLA, IngredienteTaco.CARNE, IngredienteTaco.SALSA};

    public Ayudante(Plancha plancha, PanelTacos panel) {
        this.plancha = plancha;
        this.panel = panel;
    }

    @Override
    public void run() {
        try {
            while (true) {
                if (plancha.getIngrediente1() == IngredienteTaco.NADA) {
                    int idx1 = random.nextInt(3);
                    int idx2;
                    do {
                        idx2 = random.nextInt(3);
                    } while (idx1 == idx2);
                    
                    plancha.ponerIngredientes(todosLosIngredientes[idx1], todosLosIngredientes[idx2]);
                    panel.repaint();
                }
                Thread.sleep(500); 
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}