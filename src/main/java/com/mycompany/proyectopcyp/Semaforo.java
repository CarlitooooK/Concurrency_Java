package com.mycompany.proyectopcyp;

public class Semaforo {
    private int permisos;
    
    public Semaforo(int permisosIniciales) {
        this.permisos = permisosIniciales;
    }
    
    public synchronized void acquire() throws InterruptedException {
        while (permisos == 0) {
            wait();
        }
        permisos--;
    }
    
    public synchronized void release() {
        permisos++;
        notify();
    }
    
    public synchronized int getPermisos() {
        return permisos;
    }
}