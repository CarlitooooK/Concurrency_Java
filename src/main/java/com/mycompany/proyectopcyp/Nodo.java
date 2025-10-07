package com.mycompany.proyectopcyp;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

    public class Nodo{
        public String tipo;
        public int x, y;
        public int size = 70;

        public Nodo(String tipo, int x, int y) {
            this.tipo = tipo;
            this.x = x;
            this.y = y;
        }

        public void dibujar(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            if (tipo.startsWith("R")){
                g2.setColor(Color.RED);
                g2.fill(new Rectangle2D.Double(x, y, size, size));
            }else {
                g2.setColor(Color.BLUE);
                g2.fill(new Ellipse2D.Double(x, y, size, size));
            }
            
            g2.setColor(Color.WHITE);
            g2.drawString(tipo, x + 27, y + 40);
        }

        //Para dectectar si un click o el mouse está dentro de un nodo
        public boolean contiene(int puntoX, int puntoY) {
            if (tipo.startsWith("R")) {
       /*Devuelve true si la coordenada X del punto está entre el lado izquierdo y el lado derecho (x + size) del cuadrado 
        y si la coordenada Y del punto está entre el lado superior y el lado inferior (y + size) */
                return puntoX >= x && puntoX <= x + size && puntoY >= y && puntoY <= y + size;
            } else {
              //Calcula la distancia horizontal (dx) y vertical (dy) del punto de clic con respecto al centro del círculo
                double dx = puntoX - (x + size / 2.0),dy = puntoY - (y + size / 2.0);
                //Se aplica pitagoras comparando el cuadrado de la distancia con el cuadrado del radio
                //Si la distancia al cuadrado es menor o igual al radio al cuadrado, el punto está dentro del círculo y el método devuelve true
                return dx * dx + dy * dy <= (size / 2.0) * (size / 2.0);
            }
        }
    }