package com.mycompany.proyectopcyp;

import java.util.concurrent.Semaphore;

public class TanqueSemaforo implements ITanque{
    private int capacidad = 10;
    private int nivel = 0;

    // Semáforo de conteo
    private Semaphore items = new Semaphore(0); // empieza vacío
    private Semaphore espacios = new Semaphore(capacidad); // empieza lleno de huecos
    private Semaphore mutex = new Semaphore(1); // protege la sección crítica

    public void producir() throws InterruptedException {
        espacios.acquire();   // espera un espacio libre
        mutex.acquire();      // entra a sección crítica
        nivel++;
        System.out.println("Productor produce → Nivel: " + nivel);
        mutex.release();      // libera sección crítica
        items.release();      // ahora hay un ítem más
    }

    public void consumir() throws InterruptedException {
        items.acquire();      // espera que haya al menos un ítem
        mutex.acquire();
        nivel--;
        System.out.println("Consumidor consume → Nivel: " + nivel);
        mutex.release();
        espacios.release();   // deja un espacio libre
    }
    
    @Override
    public int getNivelActual() {
        return nivel;
    }
    
    public int getCapacidad(){
        return capacidad;
    }
}
