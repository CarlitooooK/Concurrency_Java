package com.mycompany.proyectopcyp;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;

public class BarberiaSemaforo {
    private final int numSillasEspera;
    private final Queue<Cliente> clientesEsperando = new LinkedList<>();

    // Semáforos
    private final Semaphore clientes = new Semaphore(0); // número de clientes esperando
    private final Semaphore barberos = new Semaphore(0); // barbero disponible
    private final Semaphore mutex = new Semaphore(1);    // exclusión mutua para la cola

    public BarberiaSemaforo(int numSillasEspera) {
        this.numSillasEspera = numSillasEspera;
    }

    public boolean clienteLlega(Cliente cliente) throws InterruptedException {
        mutex.acquire();
        if (clientesEsperando.size() < numSillasEspera) {
            clientesEsperando.add(cliente);
            cliente.setEstado(EstadoBarberia.ESPERANDO);
            System.out.println(cliente.getNombre() + " se sienta a esperar.");
            clientes.release(); // hay un nuevo cliente esperando
            mutex.release();
            barberos.acquire(); // espera a ser atendido
            return true;
        } else {
            System.out.println(cliente.getNombre() + " se va, no hay sillas disponibles.");
            mutex.release();
            return false;
        }
    }

    public Cliente atenderCliente() throws InterruptedException {
        clientes.acquire(); // espera a que llegue un cliente
        mutex.acquire();
        Cliente cliente = clientesEsperando.poll();
        mutex.release();
        barberos.release(); // indica que el barbero está disponible
        return cliente;
    }

    public int getNumSillasEspera() {
        return numSillasEspera;
    }

    public Queue<Cliente> getClientesEsperando() {
        return clientesEsperando;
    }
}
