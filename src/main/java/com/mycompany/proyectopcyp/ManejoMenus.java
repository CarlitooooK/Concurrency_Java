package com.mycompany.proyectopcyp;

import javax.swing.*;

public class ManejoMenus {
    
    private JMenu archivo, synch, problemas;
    private JMenuBar barra;
    private JMenuItem abrir, guardar, nuevo, cerrar;
    private JMenuItem mutex, semaforos, vcondicion, monitores, barreras;
    private JMenuItem prodcons, filosofos, barbero, tacos, lecescr, miproyecto;
    
    private ManejoArchivos manejoArchivo;
    private ProyectoPCyP framePadre; // Referencia al frame principal
    
    public ManejoMenus(ManejoArchivos manejoArchivo, ProyectoPCyP framePadre) {
        this.manejoArchivo = manejoArchivo;
        this.framePadre = framePadre;
        inicializarMenus();
    }
    
    private void inicializarMenus(){
        
        archivo = new JMenu("Archivo");
        barra = new JMenuBar();
        nuevo = new JMenuItem("Nuevo"); 
        abrir = new JMenuItem("Abrir"); 
        guardar = new JMenuItem("Guardar");
        cerrar = new JMenuItem("Cerrar");
        archivo.add(nuevo);
        archivo.add(abrir);
        archivo.add(guardar);
        archivo.add(cerrar);
        
        nuevo.addActionListener(e -> {
            if (manejoArchivo.nuevoArchivo()) {
                actualizarTitulo();
            }
        });
        
        abrir.addActionListener(e -> {
            if (manejoArchivo.abrirArchivo()) {
                actualizarTitulo();
            }
        });
        
        guardar.addActionListener(e -> {
            if (manejoArchivo.guardarArchivo()) {
                actualizarTitulo();
            }
        });
        
        cerrar.addActionListener(e -> {
            if (manejoArchivo.cerrarAplicacion()) {
                System.exit(0);
            }
        });       
        
        synch = new JMenu("Synch");
        mutex = new JMenuItem("Mutex");
        semaforos = new JMenuItem("Semáforos");
        vcondicion = new JMenuItem("Variable de condición");
        monitores = new JMenuItem("Monitores");
        barreras = new JMenuItem("Barreras");
        synch.add(mutex);
        synch.add(semaforos);
        synch.add(vcondicion);
        synch.add(monitores);
        synch.add(barreras);
        
        mutex.addActionListener(e->{
            
            if(manejoArchivo.nuevoArchivo()){
                framePadre.refreshPanelDerecho();
                framePadre.aplicarMutexAlProblemaActual();
            }
        
        });
        
        problemas = new JMenu("Problemas");
        
        prodcons = new JMenuItem("Productor-Consumidor");
        
        prodcons.addActionListener(e->{
            
            if(manejoArchivo.nuevoArchivo()){
                framePadre.refreshPanelDerecho();
                framePadre.setProblemaActual(TipoSimulacion.PRODUCTOR_CONSUMIDOR);
                framePadre.iniciarSimulacion(TipoSimulacion.PRODUCTOR_CONSUMIDOR);          
            }
            
        });
        
        filosofos = new JMenuItem("Cena de los filósofos");
        
        filosofos.addActionListener(e->{
            if(manejoArchivo.nuevoArchivo()){
                framePadre.refreshPanelDerecho();
                framePadre.setProblemaActual(TipoSimulacion.FILOSOFOS);
                framePadre.iniciarSimulacion(TipoSimulacion.FILOSOFOS);
            }
        });
        
        barbero = new JMenuItem("Barbero dormilón");
        
        barbero.addActionListener(e->{
            if(manejoArchivo.nuevoArchivo()){
                framePadre.refreshPanelDerecho();
                framePadre.setProblemaActual(TipoSimulacion.BARBERO);
                framePadre.iniciarSimulacion(TipoSimulacion.BARBERO);
            }
        });
        
        tacos = new JMenuItem("Fumadores");
        
        tacos.addActionListener(e->{
           
            if(manejoArchivo.nuevoArchivo()){
                framePadre.refreshPanelDerecho();
                framePadre.setProblemaActual(TipoSimulacion.TACOS);
                framePadre.iniciarSimulacion(TipoSimulacion.TACOS);            
            }
            
        });
                
        lecescr = new JMenuItem("Lectores-Escritores");
        
        lecescr.addActionListener(e->{
            
            if (manejoArchivo.nuevoArchivo()) {
            framePadre.refreshPanelDerecho();
            framePadre.setProblemaActual(TipoSimulacion.LECTORES_ESCRITORES);
            framePadre.iniciarSimulacion(TipoSimulacion.LECTORES_ESCRITORES);            
            }
            
        });
        
        semaforos.addActionListener(e->{
            if(manejoArchivo.nuevoArchivo()){
                framePadre.refreshPanelDerecho();
                framePadre.aplicarSemaforoAlProblemaActual();  
            }
        });
        ;
        
        miproyecto = new JMenuItem("Mi proyecto");
        problemas.add(prodcons);
        problemas.add(filosofos);
        problemas.add(barbero);
        problemas.add(tacos);
        problemas.add(lecescr);
        problemas.add(miproyecto);
        
        barra.add(archivo);
        barra.add(synch);
        barra.add(problemas);
       
    }
    
    public JMenuBar getMenuBar() {
        return barra;
    }
    
    public void actualizarTitulo() {
         if (framePadre != null) {
            framePadre.setTitle(manejoArchivo.getTitulo());
        }
    }
}
