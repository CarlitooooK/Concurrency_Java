package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class PanelBarbero extends JPanel {
    private Barbero barbero;
    private volatile EstadoBarberia estadoBarberoInseguro = EstadoBarberia.DURMIENDO; 
    private  int numSillasEspera;
    private final TipoSimulacion tipo;

    private  Barberia barberiaSegura;
    private  BarberiaSinMutex barberiaInsegura;
    private final List<Cliente> clientes; 

    // Paleta de colores profesional
    private static final Color FONDO = new Color(248, 250, 252);
    private static final Color SILLA_BARBERO = new Color(239, 68, 68);
    private static final Color SILLA_ESPERA = new Color(59, 130, 246);
    private static final Color BARBERO_DURMIENDO = new Color(148, 163, 184);
    private static final Color BARBERO_TRABAJANDO = new Color(251, 146, 60);
    private static final Color CLIENTE = new Color(34, 197, 94);
    private static final Color TEXTO = new Color(30, 41, 59);
    private static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);
    private static final Color SOMBRA = new Color(0, 0, 0, 30);
    private static final Color ACENTO = new Color(168, 85, 247);

    public PanelBarbero(List<Cliente> clientes, Object barberiaModel, TipoSimulacion tipo) {
        this.clientes = clientes;
        this.tipo = tipo;
        
        if (tipo == TipoSimulacion.BARBERO_MUTEX) {
            this.barberiaSegura = (Barberia) barberiaModel;
            this.barberiaInsegura = null;
            this.numSillasEspera = this.barberiaSegura.getNumSillasEspera();
        } else if(tipo==TipoSimulacion.BARBERO){
            this.barberiaInsegura = (BarberiaSinMutex) barberiaModel;
            this.barberiaSegura = null;
            this.numSillasEspera = this.barberiaInsegura.numSillasEspera;
        } else if(tipo==TipoSimulacion.BARBERO_SEMAFORO){
            this.barberiaInsegura = null;
            this.barberiaSegura = null;
            BarberiaSemaforo barberiaSem = (BarberiaSemaforo) barberiaModel;
            this.numSillasEspera = barberiaSem.getNumSillasEspera();
            
        }

        setBackground(FONDO);
        setLayout(null);

        if(tipo == TipoSimulacion.BARBERO_MUTEX){
            JLabel titulo = new JLabel("Mutex");
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
            titulo.setForeground(ACENTO);
            titulo.setBounds(0, 0, 450, 100);
            this.add(titulo);
        }
        if(tipo == TipoSimulacion.BARBERO_SEMAFORO){
            JLabel titulo = new JLabel("Semaforos");
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
            titulo.setForeground(ACENTO);
            titulo.setBounds(0, 0, 450, 100);
            this.add(titulo);
        }
        
    }

    public void setBarbero(Barbero barbero) {
        this.barbero = barbero;
    }

    public void setEstadoBarbero(EstadoBarberia estado) {
        this.estadoBarberoInseguro = estado;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Dibuja silla del barbero con sombra y estilo moderno
        dibujarSombra(g2d, 50, 200, 60, 60);
        g2d.setColor(SILLA_BARBERO);
        RoundRectangle2D sillaBarbero = new RoundRectangle2D.Double(50, 200, 60, 60, 15, 15);
        g2d.fill(sillaBarbero);
        
        // Borde sutil
        g2d.setColor(new Color(220, 38, 38));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(sillaBarbero);
        
        // Etiqueta con fondo
        dibujarEtiqueta(g2d, "Silla de Corte", 55, 270);

        // Dibuja sillas de espera con diseño moderno
        for (int i = 0; i < numSillasEspera; i++) {
            int x = 150 + i * 70;
            dibujarSombra(g2d, x, 200, 50, 50);
            g2d.setColor(SILLA_ESPERA);
            RoundRectangle2D sillaEspera = new RoundRectangle2D.Double(x, 200, 50, 50, 12, 12);
            g2d.fill(sillaEspera);
            
            g2d.setColor(new Color(37, 99, 235));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(sillaEspera);
        }
        
        dibujarEtiqueta(g2d, "Sala de Espera", 150, 270);

        // Dibuja al barbero con estilo mejorado
        EstadoBarberia estadoActualBarbero = (tipo == TipoSimulacion.BARBERO_MUTEX && barbero != null) 
            ? barbero.getEstado() 
            : estadoBarberoInseguro;
        
        dibujarBarbero(g2d, estadoActualBarbero);
        
        // Dibuja los clientes
        if (tipo == TipoSimulacion.BARBERO_MUTEX) {
            dibujarClientesSeguros(g2d);
        } else {
            dibujarClientesInseguros(g2d);
        }
    }

    private void dibujarSombra(Graphics2D g2d, int x, int y, int ancho, int alto) {
        g2d.setColor(SOMBRA);
        g2d.fillRoundRect(x + 3, y + 3, ancho, alto, 15, 15);
    }

    private void dibujarEtiqueta(Graphics2D g2d, String texto, int x, int y) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        int ancho = fm.stringWidth(texto);
        
        // Fondo de etiqueta
        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.fillRoundRect(x - 5, y - 15, ancho + 10, 20, 10, 10);
        
        // Texto
        g2d.setColor(TEXTO);
        g2d.drawString(texto, x, y);
    }

    private void dibujarBarbero(Graphics2D g2d, EstadoBarberia estado) {
        // Sombra del barbero
        g2d.setColor(SOMBRA);
        g2d.fillOval(63, 153, 40, 40);
        
        // Cuerpo del barbero
        if (estado == EstadoBarberia.DURMIENDO) {
            g2d.setColor(BARBERO_DURMIENDO);
            g2d.fillOval(60, 150, 40, 40);
            
            // Borde
            g2d.setColor(new Color(100, 116, 139));
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawOval(60, 150, 40, 40);
            
            // Zzz animado
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2d.setColor(TEXTO_SECUNDARIO);
            g2d.drawString("Z", 105, 155);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2d.drawString("z", 113, 160);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2d.drawString("z", 119, 165);
        } else {
            // Gradiente para barbero trabajando
            GradientPaint gp = new GradientPaint(60, 150, BARBERO_TRABAJANDO, 
                                                  100, 190, new Color(234, 88, 12));
            g2d.setPaint(gp);
            g2d.fillOval(60, 150, 40, 40);
            
            // Borde
            g2d.setColor(new Color(194, 65, 12));
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawOval(60, 150, 40, 40);
            
            // Indicador de actividad
            g2d.setColor(Color.WHITE);
            g2d.fillOval(73, 163, 14, 14);
        }
        
        // Etiqueta del barbero
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2d.setColor(TEXTO);
        g2d.drawString("Barbero", 58, 130);
        
        // Estado
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2d.setColor(TEXTO_SECUNDARIO);
        String estadoTexto = estado == EstadoBarberia.DURMIENDO ? "Durmiendo" : "Cortando";
        g2d.drawString(estadoTexto, 60, 143);
    }

    private void dibujarClientesSeguros(Graphics2D g2d) {
        int sillasOcupadas = 0;
        if (clientes == null) return;
        
        synchronized (clientes) {
            for (Cliente cliente : new java.util.ArrayList<>(clientes)) {
                if (cliente.getEstado() == EstadoBarberia.EN_SILLA) {
                    dibujarCliente(g2d, 60, 210);
                } else if (cliente.getEstado() == EstadoBarberia.ESPERANDO) {
                    if (sillasOcupadas < numSillasEspera) {
                        dibujarCliente(g2d, 155 + sillasOcupadas * 70, 205);
                        sillasOcupadas++;
                    }
                }
            }
        }
    }

    private void dibujarClientesInseguros(Graphics2D g2d) {
        if (estadoBarberoInseguro == EstadoBarberia.CORTANDO) {
            dibujarCliente(g2d, 60, 210);
        }

        int i = 0;
        if (barberiaInsegura != null) {
            for (Object cliente : barberiaInsegura.clientesEsperando.toArray()) {
                if (i < numSillasEspera) {
                    dibujarCliente(g2d, 155 + i * 70, 205);
                    i++;
                }
            }
        }
    }

    private void dibujarCliente(Graphics2D g2d, int x, int y) {
        // Sombra
        g2d.setColor(SOMBRA);
        g2d.fillOval(x + 3, y + 3, 40, 40);
        
        // Gradiente del cliente
        GradientPaint gp = new GradientPaint(x, y, CLIENTE, 
                                              x + 40, y + 40, new Color(21, 128, 61));
        g2d.setPaint(gp);
        g2d.fillOval(x, y, 40, 40);
        
        // Borde
        g2d.setColor(new Color(22, 163, 74));
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawOval(x, y, 40, 40);
        
        // Detalle interior (cara simplificada)
        g2d.setColor(Color.WHITE);
        g2d.fillOval(x + 12, y + 15, 6, 6);
        g2d.fillOval(x + 22, y + 15, 6, 6);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawArc(x + 13, y + 20, 14, 10, 0, -180);
    }
}