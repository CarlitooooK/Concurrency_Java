package com.mycompany.proyectopcyp;

public class Conexion{
    public Nodo inicio, fin;
    public double xInicio, yInicio, xFin, yFin;//coordenadas donde debe dibujarse la linea
    public String accion = "Asignar";

        public Conexion(Nodo inicio, Nodo fin) {
            this.inicio = inicio;
            this.fin = fin;
            calcularLineas();
        }
        
        public void calcularLineas() {
            //Calcula las coordenadas del centro de ambos nodos
            double cx1 = inicio.x + inicio.size / 2.0, cy1 = inicio.y + inicio.size / 2.0,
                   cx2 = fin.x + fin.size / 2.0, cy2 = fin.y + fin.size / 2.0;
            
            //calcula las diferencias en X y Y para formar un vector
            double dx = cx2 - cx1, dy = cy2 - cy1;
            //Con pitagoras se calcula la distanncia total entre los centros de los nodos
            double distancia = Math.sqrt(dx * dx + dy * dy);

            if (distancia == 0) { //Si los nodos están en el mismo lugar
                xInicio = cx1;
                yInicio = cy1;
                xFin = cx2;
                yFin = cy2;
                return;
            }

            //Para modificar el punto final, al borde de un nodo
            double radio = fin.size / 2.0;
            //Si el nodo es un Recurso
            if (fin.tipo.startsWith("Recurso")) {
                double sx, sy; //Variables para determinar la dirección
                    if (dx > 0) {
                        sx = 1; //Movimiento a la derecha
                    } else if (dx < 0) {
                        sx = -1; //Movimiento a la izquierda
                    } else {
                        sx = 0; //Si no hay movimiento horizontal
                    }
                    if (dy > 0) {
                        sy = 1; //Movimiento arriba
                    } else if (dy < 0) {
                        sy = -1; //Movimiento abajo
                    } else {
                        sy = 0; //No hay movimiento vertical
                    }
                   
                //Si la linea se aproxima al cuadrado más horizontalmente que verticalmente
                if (Math.abs(dx) > Math.abs(dy)) {
                    ////cx2 se mueve al borde del cuadrado  y se recalcula cy2 para que el punto iga la trayectoria original
                    cx2 -= sx * radio; 
                    cy2 = cy1 + dy * ((Math.abs(dx) - radio) / Math.abs(dx));
                } else { //Si la linea se aproxima vertical, se hace el cálculo opuesto
                    cy2 -= sy * radio;
                    cx2 = cx1 + dx * ((Math.abs(dy) - radio) / Math.abs(dy));
                }
            } else { //Si es un proceso
           /*se toma el vector de la línea (dx, dy), se escala para que su longitud sea (distancia - radio) y se le suma al punto de inicio 
            el resultado es un nuevo punto que está exactamente a una distancia de un radio del centro del nodo de destino, justo en su borde*/
                cx2 = cx1 + dx * (distancia - radio) / distancia;
                cy2 = cy1 + dy * (distancia - radio) / distancia;
            }

            xInicio = cx1; //Inicio siempre es el centro del nodode origen
            yInicio = cy1;
            xFin = cx2; //Final establece las nuevas coordenadas
            yFin = cy2;
        }
    }