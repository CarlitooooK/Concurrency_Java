package com.mycompany.proyectopcyp;

public class Cliente implements Runnable {
    private final int id;
    private final Barberia barberia;
    private volatile EstadoBarberia estado;
    private final Object lock = new Object();

    public Cliente(int id, Barberia barberia) {
        this.id = id;
        this.barberia = barberia;
        this.estado = EstadoBarberia.ESPERANDO;
    }

    public String getNombre() { 
        return "Cliente-" + id; 
    }
    public EstadoBarberia getEstado() { 
        return estado; 
    }
    public void setEstado(EstadoBarberia estado) { 
        this.estado = estado; 
    }

    public void esperarCorte() throws InterruptedException {
        synchronized (lock) {
            lock.wait();
        }
    }

    public void corteTerminado() {
        synchronized (lock) {
            lock.notify();
        }
    }

    @Override
    public void run() {
        try {
            if (barberia.clienteLlega(this)) {
                // Si consiguió silla, el hilo se detiene aquí hasta que corteTerminado() lo despierte.
                esperarCorte();
            }
            // Si no consiguió silla, o si ya le cortaron el pelo, se va.
            this.estado = EstadoBarberia.SE_VA;
            
        } catch (InterruptedException e) {
            // Si el hilo es interrumpido mientras espera, se detiene limpiamente.
            this.estado = EstadoBarberia.SE_VA;
            Thread.currentThread().interrupt();
        }
    }
}