package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PanelDibujo extends JPanel{
    
    private List<Nodo> nodos;
    private List<Conexion> conexiones;
    private boolean modoConexion = false;
    private Nodo nodoConexionInicio = null;
    private int mouseX, mouseY;

    public PanelDibujo(List<Nodo> nodos, List<Conexion> conexiones) {
        this.nodos = nodos;
        this.conexiones = conexiones;
        setBackground(Color.WHITE);
        setOpaque(true);
    }   

    public void setModoConexion(boolean activo, Nodo inicio, int x, int y) {
        this.modoConexion = activo;
        this.nodoConexionInicio = inicio;
        this.mouseX = x;
        this.mouseY = y;
    }

    public void setPosicionMouse(int x, int y) {
        this.mouseX = x;
        this.mouseY = y;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g; 

        // Primero se dibujan las flechas
        for (int i=0;i<conexiones.size();i++) {
            Conexion c = conexiones.get(i);
            c.calcularLineas();
            direccion(g2, c);
        }

        // Línea temporal durante modo conexión
        if (modoConexion && nodoConexionInicio != null) {
            g2.setColor(Color.BLACK);

            double x1 = nodoConexionInicio.x + nodoConexionInicio.size / 2.0;
            double y1 = nodoConexionInicio.y + nodoConexionInicio.size / 2.0;
            g2.drawLine((int) x1, (int) y1, mouseX, mouseY);
            
            // Dibujar punta de flecha temporal
            double dx = mouseX - x1;
            double dy = mouseY - y1;
            double theta = Math.atan2(dy, dx);
            double phi = Math.toRadians(25);
            int largo = 15;
            int x3 = (int) (mouseX - largo * Math.cos(theta + phi));
            int y3 = (int) (mouseY - largo * Math.sin(theta + phi));
            int x4 = (int) (mouseX - largo * Math.cos(theta - phi));
            int y4 = (int) (mouseY - largo * Math.sin(theta - phi));
            g2.drawLine(mouseX, mouseY, x3, y3);
            g2.drawLine(mouseX, mouseY, x4, y4);
        }

        // Se dibujan los nodos
        for (int i=0;i<nodos.size();i++) {
            Nodo n = nodos.get(i);
            n.dibujar(g);
        }
    }
    
    // DIBUJAR CONEXIÓN (línea + punta)
    private void direccion(Graphics2D g2, Conexion c) {
        Color color;
        if(c.accion!=null && c.accion.equals("Asignar")){
            color=Color.GREEN;
        }else{
            color = Color.ORANGE;
        }
        g2.setColor(color);
        g2.drawLine((int) c.xInicio, (int) c.yInicio, (int) c.xFin, (int) c.yFin);

        double dx = c.xFin - c.xInicio;
        double dy = c.yFin - c.yInicio;
        double theta = Math.atan2(dy, dx);
        double phi = Math.toRadians(25); 
        int largo = 15;
        int x3 = (int) (c.xFin - largo * Math.cos(theta + phi));
        int y3 = (int) (c.yFin - largo * Math.sin(theta + phi));
        int x4 = (int) (c.xFin - largo * Math.cos(theta - phi));
        int y4 = (int) (c.yFin - largo * Math.sin(theta - phi));
        g2.drawLine((int) c.xFin, (int) c.yFin, x3, y3);
        g2.drawLine((int) c.xFin, (int) c.yFin, x4, y4);
    }
}