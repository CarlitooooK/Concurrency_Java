package com.mycompany.proyectopcyp;

public class TenedorSinMutex implements TenedorInterface{
    
    private  boolean ocupado = false;
    
    @Override
    public void tomar() throws InterruptedException{
        while(ocupado){
            Thread.sleep(100);
        }
        ocupado=true;
    }
    
    @Override
    public void soltar(){
    }
    
    @Override
    public boolean estaOcupado(){
    return ocupado;
    }
}
