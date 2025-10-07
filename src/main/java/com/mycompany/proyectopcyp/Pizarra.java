package com.mycompany.proyectopcyp;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Pizarra {
    private String texto = " ";
    private int numeroLectores = 0;
    private boolean escribiendo = false;
    private final Lock mutex = new ReentrantLock();
    private final Condition puedeLeer = mutex.newCondition();
    private final Condition puedeEscribir = mutex.newCondition();


    public void empezarLeer() throws InterruptedException {
        mutex.lock();
        try {
            while (escribiendo) {
                puedeLeer.await();
            }
            numeroLectores++;
        } finally {
            mutex.unlock();
        }
    }

    public void terminarLeer() {
        mutex.lock();
        try {
            numeroLectores--;
            if (numeroLectores == 0) {
                puedeEscribir.signalAll(); // Avisa a los escritores que ya pueden pasar
            }
        } finally {
            mutex.unlock();
        }
    }

    public void empezarEscribir() throws InterruptedException {
        mutex.lock();
        try {
            while (numeroLectores > 0 || escribiendo) {
                puedeEscribir.await();
            }
            escribiendo = true;
        } finally {
            mutex.unlock();
        }
    }

    public void terminarEscribir() {
        mutex.lock();
        try {
            escribiendo = false;
            // Despierta a todos, tanto lectores como escritores
            puedeLeer.signalAll();
            puedeEscribir.signalAll();
        } finally {
            mutex.unlock();
        }
    }
    
    public void escribirSinMutex(String nuevoTexto) {
        this.texto = nuevoTexto;
    }

    public String leerSinMutex() {
        return this.texto;
    }
    
    
    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}