package com.mycompany.proyectopcyp;

import java.util.EnumSet;
import java.util.Random;

public class Taquero implements Runnable{
    
    private final IngredienteTaco miIngrediente;
    private final Plancha plancha;
    private final PanelTacos panel;
    private volatile EstadoTaquero estado = EstadoTaquero.ESPERANDO;
    private final Random random = new Random();

    public Taquero(IngredienteTaco miIngrediente, Plancha plancha, PanelTacos panel) {
        this.miIngrediente = miIngrediente;
        this.plancha = plancha;
        this.panel = panel;
    }
    
    public EstadoTaquero getEstado(){
        return estado;
    }
    
    public IngredienteTaco getMiIngrediente(){
        return miIngrediente;
    }
    
    @Override
    public void run(){
        
        try{
            while(true){
                EnumSet<IngredienteTaco> ingredietesFaltantes = EnumSet.complementOf(EnumSet.of(miIngrediente,IngredienteTaco.NADA));
                IngredienteTaco[] faltantes = ingredietesFaltantes.toArray(new IngredienteTaco[0]);
                
                if(plancha.tieneIngredientes(faltantes[0], faltantes[1])){
                    plancha.limpiarPlancha();
                    estado = EstadoTaquero.PREPARANDO;
                    panel.repaint();
                    Thread.sleep(random.nextInt(4000)+1000);
                    
                    estado = EstadoTaquero.ESPERANDO;
                    panel.repaint();
                }
                Thread.sleep(1000);
            }
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
    
    
    
}
