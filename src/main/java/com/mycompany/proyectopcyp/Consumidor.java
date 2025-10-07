package com.mycompany.proyectopcyp;

public class Consumidor implements Runnable {
    private final Tanque tanque;
    private final TanqueAgua panelAgua;

    public Consumidor(Tanque tanque, TanqueAgua panelAgua) {
        this.tanque = tanque;
        this.panelAgua = panelAgua;
    }

    @Override
    public void run() {
        try {
            while (true) {
                tanque.vaciar();
                panelAgua.repaint();
                Thread.sleep((long) (Math.random() * 1000));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}