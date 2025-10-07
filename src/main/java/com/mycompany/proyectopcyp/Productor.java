package com.mycompany.proyectopcyp;

public class Productor implements Runnable {
    private final Tanque tanque;
    private final TanqueAgua panelAgua;

    public Productor(Tanque tanque, TanqueAgua panelAgua) {
        this.tanque = tanque;
        this.panelAgua = panelAgua;
    }

    @Override
    public void run() {
        try {
            while (true) {
                tanque.llenar();
                panelAgua.repaint();
                Thread.sleep((long) (Math.random() * 800));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
