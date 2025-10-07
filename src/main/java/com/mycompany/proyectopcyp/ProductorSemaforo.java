package com.mycompany.proyectopcyp;


import com.mycompany.proyectopcyp.TanqueSemaforo;

public class ProductorSemaforo implements Runnable {
    private TanqueSemaforo tanque;
    private TanqueAgua panel;

    public ProductorSemaforo(TanqueSemaforo t, TanqueAgua p) {
        this.tanque = t;
        this.panel = p;
    }

    @Override
    public void run() {
        try {
            while (true) {
                tanque.producir();
                panel.repaint();
                Thread.sleep(500 + (long) (Math.random() * 1000));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}

