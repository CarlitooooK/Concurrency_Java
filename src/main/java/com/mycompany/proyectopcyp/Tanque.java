package com.mycompany.proyectopcyp;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Tanque implements ITanque{
    private final List<Object> pilaAgua = new ArrayList<>();
    private final int CAPACIDAD = 20;
    private final Lock mutex = new ReentrantLock();
    private final Condition hayEspacio = mutex.newCondition();
    private final Condition hayAgua = mutex.newCondition();
           
    public Tanque() {
 
    }

    public void llenar() throws InterruptedException {
        mutex.lock();
        try{
            while (pilaAgua.size() == CAPACIDAD) {
            hayEspacio.await();
            } 
            pilaAgua.add(new Object());
            hayAgua.signalAll();
        }finally{
            mutex.unlock();
        }
    }

    public synchronized void vaciar() throws InterruptedException {
        mutex.lock();
        try {
            while (pilaAgua.isEmpty()) {
                hayAgua.await(); 
            }
            pilaAgua.remove(pilaAgua.size() - 1);
            hayEspacio.signalAll(); 
        } finally {
            mutex.unlock();
        }
    }
    
    public void llenarSinMutex() {
            //Se revisa si hay espacio.
        if (pilaAgua.size() < CAPACIDAD) {
            // Otro hilo puede entrar y cambiar el estado mientras este duerme.
            try { Thread.sleep(5); } catch (InterruptedException e) {}

            //Se añade el agua
            pilaAgua.add(new Object());
        }
    }

    public void vaciarSinMutex() {
        //Revisa si hay agua.
        if (!pilaAgua.isEmpty()) {
            // La pausa que permite que otro hilo entre.
            try { Thread.sleep(5); } catch (InterruptedException e) {}

            // Se quita el agua 
            pilaAgua.remove(pilaAgua.size() - 1);
        }
    }
    
    @Override
    public int getNivelActual() {
        return pilaAgua.size();
    }
}