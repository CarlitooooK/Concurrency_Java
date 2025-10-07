package com.mycompany.proyectopcyp;

import java.util.Random;

public class Filosofo implements Runnable {
    private final int id;
    private final TenedorInterface tenedorIzquierdo;
    private final TenedorInterface tenedorDerecho;
    private final PanelFilosofos panelFilosofos;
    private volatile EstadoFilosofo estado;
    private final Random random = new Random();

    public Filosofo(int id, TenedorInterface izq, TenedorInterface der, PanelFilosofos panel) {
        this.id = id;
        this.tenedorIzquierdo = izq;
        this.tenedorDerecho = der;
        this.panelFilosofos = panel;
        this.estado = EstadoFilosofo.INICIAL;
    }

    public EstadoFilosofo getEstado() {
        return estado;
    }

    private void setEstado(EstadoFilosofo nuevoEstado) {
        this.estado = nuevoEstado;
        panelFilosofos.repaint();
    }

    @Override
    public void run() {
        try {
            Thread.sleep(1000); 

            while (true) {
                // Piensa
                setEstado(EstadoFilosofo.PENSANDO);
                Thread.sleep(random.nextInt(3000) + 2000);

                // Le da hambre
                setEstado(EstadoFilosofo.HAMBRIENTO);
                
                if (id == 5) {
                    tenedorDerecho.tomar();
                    panelFilosofos.repaint();
                    tenedorIzquierdo.tomar();
                    panelFilosofos.repaint();
                } else {
                    tenedorIzquierdo.tomar();
                    panelFilosofos.repaint();
                    tenedorDerecho.tomar();
                    panelFilosofos.repaint();
                }
                
                // Solo llega aquí si ha conseguido ambos tenedores
                setEstado(EstadoFilosofo.COMIENDO);
                Thread.sleep(random.nextInt(2000) + 500);

                // Suelta los tenedores
                tenedorDerecho.soltar();
                panelFilosofos.repaint();
                tenedorIzquierdo.soltar();
                panelFilosofos.repaint();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}