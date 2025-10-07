package com.mycompany.proyectopcyp;

import java.awt.Cursor;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;

public class ManejoMouse implements MouseListener, MouseMotionListener{
    
    private List<Nodo> nodos;
    private List<Conexion> conexiones;
    private PanelDibujo panelDibujo;
    private JPopupMenu creargrafo;
    private JMenuItem recurso, proceso, salir;
    
    private int offsetX = 0, offsetY = 0; // para calcular la posición relativa del cursor dentro de un nodo
    private Nodo nodoSeleccionado = null;
    private String tipoNodo = null; // modo creación (Proceso/Recurso)
    private Nodo nodoInicio = null;
    private boolean modoConexion = false;
    private int mouseX,mouseY;
    
    public ManejoMouse(List<Nodo> nodos, List<Conexion> conexiones, PanelDibujo panelDibujo) {
        this.nodos = nodos;
        this.conexiones = conexiones;
        this.panelDibujo = panelDibujo;
        inicializarMenus();
    }
    
    private void inicializarMenus(){
         // POPUP PARA CREAR NODOS
        creargrafo = new JPopupMenu();
        recurso = new JMenuItem("Recurso");
        proceso = new JMenuItem("Proceso");
        salir = new JMenuItem("Salir");
        creargrafo.add(proceso);
        creargrafo.add(recurso);
        creargrafo.add(salir);

        recurso.addActionListener(e -> {
            tipoNodo = "Recurso";
            creargrafo.setVisible(false);
        });
        proceso.addActionListener(e -> {
            tipoNodo = "Proceso";
            creargrafo.setVisible(false);
        });

    }
    
    @Override
    public void mouseClicked(MouseEvent e) {
    }
       
    @Override
       public void mousePressed(MouseEvent e) {
                int posicionnodoX = e.getX();
                int posicionnodoY = e.getY();

                // Si está el modo creación de nodo, se crea en la posición del click
                if (tipoNodo != null){ //Tipo nodo es proceso o recurso
                    if (tipoNodo.equals("Recurso")) {
                            nodos.add(new Nodo("R " + (nodos.stream().filter(n -> n.tipo.startsWith("R")).count() + 1), 
                                  posicionnodoX, posicionnodoY));
                    } else {
                         nodos.add(new Nodo("P " + (nodos.stream().filter(n -> n.tipo.startsWith("P")).count() + 1), 
                                 posicionnodoX, posicionnodoY));
                    }
                    tipoNodo = null; //Se desactiva el "modo de creacion
                    panelDibujo.setCursor(Cursor.getDefaultCursor());
                    panelDibujo.repaint();
                    return; 
                }

             /*Si se está esperando la acción pendiente (se eligió Asignar/Solicitar), el siguiente
             clic izquierdo debe seleccionar el nodo destino y crear la conexión */
                if (modoConexion && nodoInicio != null) {
                    //Si el click es con botón izquierdo
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        Nodo destino = null;
                        for (int i=0;i<nodos.size();i++) { //Itera sobre todos los nodos para encontrar el destino
                            Nodo n= nodos.get(i);
                            if (n.contiene(posicionnodoX, posicionnodoY)) {
                                destino = n;
                                break;
                            }
                        }
                        
                     if(destino!=null){
                         String tipoConexion;
                         if(nodoInicio.tipo.startsWith("P") && destino.tipo.startsWith("R")){
                             tipoConexion="Solicitar";
                         }
                         else if(nodoInicio.tipo.startsWith("R") && destino.tipo.startsWith("P")){
                             tipoConexion="Asignar";
                         }
                         else{
                             tipoConexion=null;
                         }
                     
                //Se valida que se haya encontrado un nodo de destino válido, que haya un nodo de inicio y que el nodo de destino sea diferente al de inicio
                        if (tipoConexion!=null) {
                            Conexion c = new Conexion(nodoInicio, destino); //Se crea la conexión
                            c.accion = tipoConexion; //Se le asigna el tipo de conexión
                            conexiones.add(c); //Se añade la conexión a la lista
                        } 
                     }
                      // limpiar estado para salir del "modo de conexión"
                      modoConexion = false;
                      nodoInicio = null;
                      panelDibujo.setModoConexion(false, null,0,0);
                      panelDibujo.setCursor(Cursor.getDefaultCursor());
                      panelDibujo.repaint();
                    } else if(SwingUtilities.isRightMouseButton(e)){
                            // si no seleccionó nodo destino válido, se cancela el modo
                        modoConexion = false;
                        nodoInicio = null;
                        panelDibujo.setModoConexion(false, null,0,0);
                        panelDibujo.setCursor(Cursor.getDefaultCursor());
                        panelDibujo.repaint();
                    }
                    return; 
                }

                // Selección normal de nodo para arrastrar / iniciar doble- clic
                nodoSeleccionado = null;
                for (int i=0;i<nodos.size();i++) {
                    Nodo n=nodos.get(i);
                    if (n.contiene(posicionnodoX, posicionnodoY)){ //Se llama al método "contiene" de la clase Nodo
                        nodoSeleccionado = n;
                        //Variables para arrastrar un Nodo
                        offsetX = posicionnodoX - n.x; //n.x y n.y son las coorednadas de la esquina superior izquierda
                        offsetY = posicionnodoY - n.y;
                        //Se calcula la distancia horizontal y vertical desde el borde izquierdo y superior del nodo, hasta el punto del clic
                        break;
                    }
                }

                //Doble click sobre un nodo que lo marca como nodoInicio y muestra el popupAccion (Modo conexión)
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e) && nodoSeleccionado != null) {
                    nodoInicio = nodoSeleccionado;
                    modoConexion=true;
                    mouseX=e.getX();
                    mouseY=e.getY();
                    panelDibujo.setModoConexion(true,nodoInicio, mouseX,mouseY);
                    panelDibujo.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                    // no se crea todavía la conexión, se espera a que elegir Asignar/Solicitar
                }

                // Click derecho muestra popup para crear nodo
                if (SwingUtilities.isRightMouseButton(e)) {
                    creargrafo.show(panelDibujo, e.getX(), e.getY());
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (nodoSeleccionado != null) {
                    nodoSeleccionado = null;
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) {
            }
            @Override
            public void mouseExited(MouseEvent e) {
            }
            @Override
            public void mouseDragged(MouseEvent e){ //Se activa mientras se arrastra el mouse con un botón presionado
                if (nodoSeleccionado != null){ //Si se hizo clic sobre un nodo
                    //Actualiza las coordenadas del nodo 
                    nodoSeleccionado.x = e.getX() - offsetX;
                    nodoSeleccionado.y = e.getY() - offsetY;
                    panelDibujo.repaint();
                }
            }
            @Override
            public void mouseMoved(MouseEvent e) { //Se activa cuando el mouse se mueve sobre el panel
              //Se almacenan las coordenadas del mouse, usadas en paintComponent para la línea temporal  
               mouseX=e.getX();
               mouseY=e.getY();
                
               if(modoConexion && nodoInicio!=null){
                    panelDibujo.setModoConexion(true,nodoInicio,mouseX,mouseY);
                    panelDibujo.repaint();
                 }
                //Se inicializa una variable bandera para saber si el cursos está sobre unn nodo
                boolean sobreNodo = false;
                for (int i=0;i<nodos.size();i++) {
                    Nodo n= nodos.get(i);
                    if (n.contiene(e.getX(), e.getY())) {
                        sobreNodo = true;
                        break;
                    }
                }

          // Si está en modo conexión pendiente, se muestra cursor de cruz para indicar "elige destino"
                if (modoConexion) {
                    panelDibujo.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                } else {
                    if(sobreNodo){ //Si está sobre un nodo, cambia el cursor
                        panelDibujo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    }else{
                        panelDibujo.setCursor(Cursor.getDefaultCursor());
                    }
                }
            } 
}