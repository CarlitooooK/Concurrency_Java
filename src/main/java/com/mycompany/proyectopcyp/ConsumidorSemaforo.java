
package com.mycompany.proyectopcyp;

public class ConsumidorSemaforo implements Runnable {
    private TanqueSemaforo tanque;
    private TanqueAgua panel;

    public ConsumidorSemaforo(TanqueSemaforo t, TanqueAgua p) {
        this.tanque = t;
        this.panel = p;
    }

    @Override
    public void run() {
        try {
            while (true) {
                tanque.consumir();
                panel.repaint();
                Thread.sleep(500 + (long) (Math.random() * 1000));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}