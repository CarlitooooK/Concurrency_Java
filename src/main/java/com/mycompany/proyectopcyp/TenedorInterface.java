package com.mycompany.proyectopcyp;

public interface TenedorInterface {
    
    void tomar() throws InterruptedException;
    void soltar();
    boolean estaOcupado();
}
