 package com.mycompany.proyectopcyp;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Barberia {
    private final int numSillasEspera;
    private final Queue<Cliente> clientesEsperando;
    private final Lock mutex = new ReentrantLock();
    private final Condition barberoDisponible = mutex.newCondition();
    private final Condition clienteDisponible = mutex.newCondition();

    public Barberia(int numSillasEspera) {
        this.numSillasEspera = numSillasEspera;
        this.clientesEsperando = new LinkedList<>();
    }

    public Cliente atenderCliente() throws InterruptedException {
        mutex.lock();
        try {
            while (clientesEsperando.isEmpty()) {
                clienteDisponible.await(); // El barbero espera a que haya un cliente
            }
            Cliente cliente = clientesEsperando.poll();
            barberoDisponible.signalAll(); // Avisa que el barbero está por ocuparse
            return cliente;
        } finally {
            mutex.unlock();
        }
    }

    public boolean clienteLlega(Cliente cliente) throws InterruptedException {
        mutex.lock();
        try {
            if (clientesEsperando.size() < numSillasEspera) {
                clientesEsperando.add(cliente);
                clienteDisponible.signalAll(); // Despierta al barbero
                return true;
            } else {
                return false;
            }
        } finally {
            mutex.unlock();
        }
    }
    
        public int getNumSillasEspera() {
        return numSillasEspera;
    }
}