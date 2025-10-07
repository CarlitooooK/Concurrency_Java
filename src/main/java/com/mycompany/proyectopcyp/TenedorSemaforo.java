package com.mycompany.proyectopcyp;

import java.util.concurrent.Semaphore;

public class TenedorSemaforo implements TenedorInterface {

    private final Semaphore semaforo = new Semaphore(1); // solo 1 filósofo puede tomarlo

    @Override
    public void tomar() throws InterruptedException {
        semaforo.acquire(); // bloquea hasta que esté libre
    }

    @Override
    public void soltar() {
        semaforo.release(); // libera el tenedor para otro filósofo
    }
    
    @Override
    public boolean estaOcupado() {
        return semaforo.availablePermits() == 0;
    }
}
