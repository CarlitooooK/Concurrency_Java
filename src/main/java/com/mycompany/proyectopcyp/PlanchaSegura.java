package com.mycompany.proyectopcyp;

import java.util.EnumSet;

//Representa la plancha como un recurso compartido seguro (thread-safe) 
//Utiliza un monitor (synchronized, wait, notifyAll) para coordinar al Ayudante y a los Taqueros.
public class PlanchaSegura {
    private IngredienteTaco ing1 = IngredienteTaco.NADA;
    private IngredienteTaco ing2 = IngredienteTaco.NADA;

   
 //El Ayudante llama a este método para poner ingredientes. Si la plancha no está vacía, su hilo se duerme (wait).
    public synchronized void ponerIngredientes(IngredienteTaco i1, IngredienteTaco i2) throws InterruptedException {
        while (this.ing1 != IngredienteTaco.NADA) {
            wait(); // Espera a que un taquero limpie la plancha
        }
        this.ing1 = i1;
        this.ing2 = i2;
        notifyAll(); // Despierta a todos los taqueros para que revisen
    }

  //Un Taquero llama a este método para tomar los ingredientes. Si la plancha no tiene los ingredientes que necesita, su hilo se duerme (wait).
    public synchronized void tomarIngredientes(IngredienteTaco necesita1, IngredienteTaco necesita2) throws InterruptedException {
        while (!tieneIngredientes(necesita1, necesita2)) {
            wait(); // Espera a que el Ayudante ponga los ingredientes correctos
        }
        this.ing1 = IngredienteTaco.NADA;
        this.ing2 = IngredienteTaco.NADA;
        notifyAll(); // Despierta al Ayudante para que pueda poner más
    }

    // Método de ayuda para la comprobación
    private boolean tieneIngredientes(IngredienteTaco i1, IngredienteTaco i2) {
        EnumSet<IngredienteTaco> enPlancha = EnumSet.of(this.ing1, this.ing2);
        EnumSet<IngredienteTaco> buscados = EnumSet.of(i1, i2);
        return enPlancha.equals(buscados);
    }

    // Getters para que el panel visual pueda dibujar
    public IngredienteTaco getIngrediente1() { 
        return ing1; 
    }
    public IngredienteTaco getIngrediente2() { 
        return ing2; 
    }
}