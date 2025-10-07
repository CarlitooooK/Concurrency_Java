package com.mycompany.proyectopcyp;

import java.util.LinkedList;
import java.util.Queue;

public class BarberiaSinMutex {
    public final int numSillasEspera;
    public final Queue<Object> clientesEsperando = new LinkedList<>();
    //volatile para asegurar que los cambios sean visibles entre hilos,
    public volatile boolean barberoDurmiendo = true;

    public BarberiaSinMutex(int numSillas) {
        this.numSillasEspera = numSillas;
    }

    public boolean haySillasLibres() {
        return clientesEsperando.size() < numSillasEspera;
    }

    public void clienteSeSienta() {
        clientesEsperando.add(new Object());
    }
    
    // Método que el barbero usará para revisar si hay clientes
    public boolean hayClientesEsperando() {
        return !clientesEsperando.isEmpty();
    }

    // Método que el barbero usará para atender
    public void atenderProximoCliente() {
        if (!clientesEsperando.isEmpty()) {
            try { Thread.sleep(5); } catch (InterruptedException e) {}
            clientesEsperando.poll();
        }
    }
}