package com.mycompany.proyectopcyp;

import java.util.EnumSet;

public class Plancha {
    
    private volatile IngredienteTaco ing1 = IngredienteTaco.NADA;
    private volatile IngredienteTaco ing2 = IngredienteTaco.NADA;
    
    public void ponerIngredientes(IngredienteTaco i1,IngredienteTaco i2){
        this.ing1=i1;
        this.ing2=i2;
    }
    
    public void limpiarPlancha(){
        this.ing1=IngredienteTaco.NADA;
        this.ing2=IngredienteTaco.NADA;
    }
    
    public boolean tieneIngredientes(IngredienteTaco i1,IngredienteTaco i2){
        EnumSet<IngredienteTaco> enPlancha = EnumSet.of(this.ing1,this.ing2);
        EnumSet<IngredienteTaco> buscados = EnumSet.of(i1,i2);
        return enPlancha.equals(buscados);
    }
    
    public IngredienteTaco getIngrediente1(){
        return ing1;
    }
    
    public IngredienteTaco getIngrediente2(){
        return ing2;
    }
}
