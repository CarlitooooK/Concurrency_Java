package com.mycompany.proyectopcyp;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Tenedor implements TenedorInterface{
    
    private boolean ocupado = false; //estado del tenedor
    private final Lock mutex = new ReentrantLock();
    private final Condition estaLibre = mutex.newCondition();
    
    @Override
    //Método sincronizado para tomar el tenedor
    public void tomar() throws InterruptedException{
        mutex.lock();
        try{
            while(ocupado){
                estaLibre.await();
            }
             ocupado = true;
       }finally{
            mutex.unlock();
        }
       
    }
    
    @Override
    public void soltar() {
        mutex.lock();
        try {
            ocupado = false;
            estaLibre.signalAll();
        } finally {
            mutex.unlock();
        }
    }
    
    @Override
    public boolean estaOcupado(){
        mutex.lock();
        try{
            return ocupado;
        }finally{
            mutex.unlock();
        }
    }
}
