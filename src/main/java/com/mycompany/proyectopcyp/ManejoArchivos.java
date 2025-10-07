package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.io.*;
import java.util.List;

public class ManejoArchivos {
    
    private File archivoActual = null; //Almacena la referencia del archivo que está siendo editado actualmente
    private boolean cambiosGuardados = true;
    private List<Nodo> nodos;
    private List<Conexion> conexiones;
    private JFrame parent;
    
    public ManejoArchivos(JFrame parent, List<Nodo> nodos, List<Conexion> conexiones) {
        this.parent = parent;
        this.nodos = nodos;
        this.conexiones = conexiones;
    }
    
  //Métodos para el menú Archivo
    public boolean nuevoArchivo(){
        // Preguntar si hay nodos o conexiones que guardar
        if (!nodos.isEmpty() || !conexiones.isEmpty()) {
            int opcion = JOptionPane.showConfirmDialog(
                parent,
                "¿Desea guardar el grafo actual antes de crear uno nuevo?",
                "Guardar grafo",
                JOptionPane.YES_NO_CANCEL_OPTION
            );
            
            if(opcion==JOptionPane.YES_OPTION){
                if(!guardarArchivo()){
                    return false;
                }
            }else if (opcion==JOptionPane.CANCEL_OPTION){
                return false;
            }
        }
        
        nodos.clear(); conexiones.clear();
        archivoActual=null;cambiosGuardados=true;
        return true;   
    }
    
    public boolean abrirArchivo(){  
        // Preguntar si hay nodos o conexiones que guardar
        if (!nodos.isEmpty() || !conexiones.isEmpty()) {
            int opcion = JOptionPane.showConfirmDialog(
                parent,
                "¿Desea guardar el grafo actual antes de abrir otro archivo?",
                "Guardar grafo",
                JOptionPane.YES_NO_CANCEL_OPTION
            );
              if (opcion == JOptionPane.YES_OPTION) {
                if (!guardarArchivo()) {
                    return false;
                }
            } else if (opcion == JOptionPane.CANCEL_OPTION) {
                return false;
            }
        }
        
        //Se abre el selector de archivos
        JFileChooser elegirArchivo = new JFileChooser(); //Instancia para navegar por ditrectorios y archivos
        //Solo muestra archivos .grafo en el selector
        elegirArchivo.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
        "Archivos de Grafo (*.grafo)","grafo"));
        
        //Si se selecciona un archivo y se da click en abrir
        if(elegirArchivo.showOpenDialog(parent)==JFileChooser.APPROVE_OPTION){
            File archivo = elegirArchivo.getSelectedFile(); //Referencia del archivo
            try{
                cargarGrafo(archivo); //Método que carga el grafo
                archivoActual=archivo;
                cambiosGuardados=true;
                return true;
            }catch(Exception e){
                JOptionPane.showMessageDialog(parent, "Error al cargar el archivo: "+ e.getMessage() 
                , "Error", JOptionPane.ERROR_MESSAGE);   
                return false;
            }
        } 
        return false;
    }
    
        public boolean guardarArchivo(){
            if(archivoActual==null){
                return guardarComo();
            }else{
                try{
                    guardarGrafo(archivoActual);
                    cambiosGuardados=true;
                    return true;
                }catch(Exception e){
                    JOptionPane.showMessageDialog(parent, "Error al guardar el archivo: "+e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }     
        }

        public boolean guardarComo() {
                JFileChooser elegirArchivo = new JFileChooser();
                elegirArchivo.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Archivos de Grafo (*.grafo)", "grafo"));
                //Si se selecciona un archivo y se da click en guardar se muestra la ventana de "Guardar como"
                if (elegirArchivo.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
                    File archivo = elegirArchivo.getSelectedFile(); //Al elegir una ubicación, se obtiene el archivo a guardar
                    //Si el archivo no termina en .grafo
                    if (!archivo.getName().toLowerCase().endsWith(".grafo")) {
                        archivo = new File(archivo.getAbsolutePath() + ".grafo"); //Se añade
                    }
                    try {
                        guardarGrafo(archivo);
                        archivoActual = archivo;
                        cambiosGuardados = true;
                        return true;
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(parent, 
                            "Error al guardar el archivo: " + e.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
                return false;
            }
        
        public boolean cerrarAplicacion() {
            // Preguntar si hay nodos o conexiones que guardar
            if (!nodos.isEmpty() || !conexiones.isEmpty()) {
                int opcion = JOptionPane.showConfirmDialog(
                    parent,
                    "¿Desea guardar el grafo actual antes de cerrar?",
                    "Guardar grafo",
                    JOptionPane.YES_NO_CANCEL_OPTION
                );

                if (opcion == JOptionPane.YES_OPTION) {
                    if (!guardarArchivo()) {
                        return false; // Si no se pudo guardar, no cerrar
                    }
                } else if (opcion == JOptionPane.CANCEL_OPTION) {
                    return false; // Cancelar cierre
                }
            }
            return true;
        }
        
    //Escribe el estado del grafo en un archivo de texto
        private void guardarGrafo(File archivo) throws IOException {
            //PrintWriter escribe linea por linea, FileWriter establece la conexión con el archivo
                try (PrintWriter writer = new PrintWriter(new FileWriter(archivo))) {
                    // Guardar contadores
                    writer.println("CONTADORES");
                    long contadorP = nodos.stream().filter(n -> n.tipo.startsWith("Proceso")).count();
                    long contadorR = nodos.stream().filter(n -> n.tipo.startsWith("Recurso")).count();
                    writer.println(contadorP);
                    writer.println(contadorR);
                    // Guardar nodos
                    writer.println("NODOS");
                    writer.println(nodos.size());
                    for (int i=0;i<nodos.size();i++) {
                        Nodo nodo=nodos.get(i);
                        writer.println(nodo.tipo + "," + nodo.x + "," + nodo.y);
                    }
                    // Guardar conexiones
                    writer.println("CONEXIONES");
                    writer.println(conexiones.size());
                    for (int i=0;i<conexiones.size();i++){
                        Conexion conexion=conexiones.get(i);
                        int indexInicio = nodos.indexOf(conexion.inicio);
                        int indexFin = nodos.indexOf(conexion.fin);
                        writer.println(indexInicio + "," + indexFin + "," + conexion.accion);
                    }
                }
            }
    
        private void cargarGrafo(File archivo) throws IOException {
                // Limpiar datos actuales
                nodos.clear();
                conexiones.clear();

                try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                    String linea;
                    // Leer contadores
                    reader.readLine(); // CONTADORES}
                    reader.readLine(); //contadorP
                    reader.readLine(); //contadorR

                    // Leer nodos
                    reader.readLine(); // NODOS
                    int numNodos = Integer.parseInt(reader.readLine());
                    for (int i = 0; i < numNodos; i++) {
                        linea = reader.readLine(); //lee la sig. linea
                        String[] partes = linea.split(","); //divide lo separado por comas, en un arrgeglo de strings
                        String tipo = partes[0];
                        int x = Integer.parseInt(partes[1]);
                        int y = Integer.parseInt(partes[2]);
                        nodos.add(new Nodo(tipo, x, y)); //Se crea un nuevo bojeto nodo, con los datos leidos
                    }

                    // Leer conexiones
                    reader.readLine(); // "CONEXIONES"
                    int numConexiones = Integer.parseInt(reader.readLine());
                    for (int i = 0; i < numConexiones; i++) {
                        linea = reader.readLine();
                        String[] partes = linea.split(",");
                        int indexInicio = Integer.parseInt(partes[0]);
                        int indexFin = Integer.parseInt(partes[1]);
                        String accion = partes[2];

                        Conexion conexion = new Conexion(nodos.get(indexInicio), nodos.get(indexFin));
                        conexion.accion = accion;
                        conexiones.add(conexion);
                    }
                }
            }
        
        public String getTitulo() {
        String titulo = "Proyecto Programación Concurrente y Paralela Otoño 2025";
        if (archivoActual != null) {
            titulo += " - " + archivoActual.getName();
        }
        if (!cambiosGuardados) {
            titulo += " *";
        }
        return titulo;
    }
        

}
