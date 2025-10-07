package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class TanqueAgua extends JPanel {
    private final ITanque tanque; 
    private final JLabel porcentaje;
    private JLabel mutex;

    // Labels para semáforo
    private JLabel lblItems;
    private JLabel semaforo;
    private JLabel lblEspacios;
    private TanqueSemaforo tanqueSemaforo; // referencia directa al semáforo

    // Paleta de colores profesional
    private static final Color FONDO = new Color(15, 23, 42);
    private static final Color TANQUE_EXTERIOR = new Color(51, 65, 85);
    private static final Color TANQUE_INTERIOR = new Color(30, 41, 59);
    private static final Color BORDE_TANQUE = new Color(148, 163, 184);
    private static final Color AGUA_BASE = new Color(6, 182, 212);
    private static final Color AGUA_CLARA = new Color(103, 232, 249);
    private static final Color ESPUMA = new Color(224, 242, 254);
    private static final Color TEXTO = new Color(241, 245, 249);
    private static final Color ACENTO = new Color(59, 130, 246);
    private static final Color SOMBRA = new Color(0, 0, 0, 100);

    public TanqueAgua(ITanque tanque, TipoSimulacion tipo) {
        this.tanque = tanque;
        setOpaque(false);
        setLayout(null);
        
        
        porcentaje = new JLabel("Nivel: 0%");
        porcentaje.setHorizontalAlignment(SwingConstants.CENTER);
        porcentaje.setFont(new Font("Segoe UI", Font.BOLD, 32));
        porcentaje.setForeground(TEXTO);

        if (tipo == TipoSimulacion.PRODUCTOR_CONSUMIDOR_MUTEX) {
            mutex = new JLabel("Mutex");
            mutex.setHorizontalAlignment(SwingConstants.CENTER);
            mutex.setFont(new Font("Segoe UI", Font.BOLD, 28));
            mutex.setForeground(ACENTO);
            mutex.setBounds(0, 0, 450, 160);
            this.add(mutex);
        }
        
        

        if (tipo == TipoSimulacion.PRODUCTOR_CONSUMIDOR_SEMAFORO) {
            if (tanque instanceof TanqueSemaforo) {
                int tanqueWidth = 300;
                int tanqueHeight = 500;
                int tanqueX = (getWidth() - tanqueWidth) / 2;
                int tanqueY = (getHeight() - tanqueHeight) / 2;

                // Posición de etiquetas debajo del tanque
                int etiquetasY = tanqueY + tanqueHeight + 400; 
                tanqueSemaforo = (TanqueSemaforo) tanque;

                // Título SEMÁFOROS (centrado arriba)
                semaforo = new JLabel("Semáforos");
                semaforo.setHorizontalAlignment(SwingConstants.CENTER);
                semaforo.setFont(new Font("Segoe UI", Font.BOLD, 26));
                semaforo.setForeground(ACENTO);
                semaforo.setBounds(0, etiquetasY + 20, 450, 40); // ocupa todo el ancho, poco alto
                this.add(semaforo);

                // Items (izquierda)
                lblItems = new JLabel("Items: 0");
                lblItems.setFont(new Font("Segoe UI", Font.BOLD, 20));
                lblItems.setForeground(new Color(34, 197, 94)); // verde bonito
                lblItems.setBounds(30, etiquetasY, 200, 30);
                this.add(lblItems);

                // Espacios (derecha)
                lblEspacios = new JLabel("Espacios: " + tanqueSemaforo.getCapacidad());
                lblEspacios.setFont(new Font("Segoe UI", Font.BOLD, 20));
                lblEspacios.setForeground(new Color(251, 191, 36)); // amarillo/naranja
                lblEspacios.setBounds(220, etiquetasY, 200, 30);
                this.add(lblEspacios);
            }
        }


        JPanel panelDibujo = new Dibujar();
        panelDibujo.setBounds(0, 0, 450, 710);
        porcentaje.setBounds(0, 0, 450, 1250);

        this.add(panelDibujo);
        this.add(porcentaje);
    }

    private class Dibujar extends JPanel {
        Dibujar() {
            setOpaque(false);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            int tanqueWidth = 300;
            int tanqueHeight = 500;
            
            int tanqueX = (getWidth() - tanqueWidth) / 2;
            int tanqueY = (getHeight() - tanqueHeight) / 2; 
            
            
            // Resplandor exterior del tanque
            for (int i = 8; i > 0; i--) {
                int alpha = 15 * i;
                g2d.setColor(new Color(59, 130, 246, alpha));
                int offset = i * 5;
                g2d.fillRoundRect(tanqueX - offset, tanqueY - offset, 
                                  tanqueWidth + offset * 2, tanqueHeight + offset * 2, 30, 30);
            }
            
            // Sombra del tanque
            g2d.setColor(SOMBRA);
            g2d.fillRoundRect(tanqueX + 8, tanqueY + 8, tanqueWidth, tanqueHeight, 25, 25);
            
            // Cuerpo exterior del tanque con gradiente
            GradientPaint gpExterior = new GradientPaint(
                tanqueX, tanqueY, TANQUE_EXTERIOR,
                tanqueX + tanqueWidth, tanqueY + tanqueHeight, new Color(71, 85, 105)
            );
            g2d.setPaint(gpExterior);
            RoundRectangle2D tanqueExterior = new RoundRectangle2D.Double(
                tanqueX, tanqueY, tanqueWidth, tanqueHeight, 25, 25
            );
            g2d.fill(tanqueExterior);
            
            // Interior del tanque (más oscuro)
            int margen = 15;
            GradientPaint gpInterior = new GradientPaint(
                tanqueX + margen, tanqueY + margen, TANQUE_INTERIOR,
                tanqueX + tanqueWidth - margen, tanqueY + tanqueHeight - margen, new Color(15, 23, 42)
            );
            g2d.setPaint(gpInterior);
            g2d.fillRoundRect(tanqueX + margen, tanqueY + margen, 
                             tanqueWidth - margen * 2, tanqueHeight - margen * 2, 15, 15);
            
            // Marcas de medición en el tanque
            g2d.setColor(new Color(148, 163, 184, 150));
            g2d.setStroke(new BasicStroke(2));
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
            int capacidad = 20;
            for (int i = 0; i <= capacidad; i += 5) {
                int y = tanqueY + tanqueHeight - ((i * tanqueHeight) / capacidad);
                g2d.drawLine(tanqueX + margen, y, tanqueX + margen + 20, y);
                g2d.drawLine(tanqueX + tanqueWidth - margen - 20, y, tanqueX + tanqueWidth - margen, y);
                
                if (i % 5 == 0) {
                    String marca = (i * 5) + "%";
                    g2d.drawString(marca, tanqueX - 35, y + 5);
                }
            }
            
            // DIBUJO DEL AGUA con efectos
            int nivelActual = tanque.getNivelActual();
            int alturaFila = tanqueHeight / capacidad;
            
            if (nivelActual > 0) {
                // Clip para mantener el agua dentro del tanque
                g2d.setClip(new RoundRectangle2D.Double(
                    tanqueX + margen, tanqueY + margen, 
                    tanqueWidth - margen * 2, tanqueHeight - margen * 2, 15, 15
                ));
                
                // Agua con gradiente vertical
                int aguaHeight = nivelActual * alturaFila;
                int aguaY = tanqueY + tanqueHeight - aguaHeight;
                
                GradientPaint gpAgua = new GradientPaint(
                    tanqueX, aguaY, AGUA_CLARA,
                    tanqueX, tanqueY + tanqueHeight, AGUA_BASE
                );
                g2d.setPaint(gpAgua);
                g2d.fillRect(tanqueX + margen, aguaY, tanqueWidth - margen * 2, aguaHeight);
                
                // Efecto de ondas en la superficie
                g2d.setColor(ESPUMA);
                Path2D onda = new Path2D.Double();
                onda.moveTo(tanqueX + margen, aguaY);
                int numOndas = 8;
                int ondaWidth = (tanqueWidth - margen * 2) / numOndas;
                for (int i = 0; i <= numOndas; i++) {
                    int x = tanqueX + margen + i * ondaWidth;
                    if (i % 2 == 0) {
                        onda.curveTo(x + ondaWidth / 3, aguaY - 5, 
                                    x + 2 * ondaWidth / 3, aguaY - 5, 
                                    x + ondaWidth, aguaY);
                    } else {
                        onda.curveTo(x + ondaWidth / 3, aguaY + 5, 
                                    x + 2 * ondaWidth / 3, aguaY + 5, 
                                    x + ondaWidth, aguaY);
                    }
                }
                g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.draw(onda);
                
                // Burbujas decorativas
                g2d.setColor(new Color(224, 242, 254, 150));
                for (int i = 0; i < 5; i++) {
                    int bx = tanqueX + margen + 30 + i * 50;
                    int by = aguaY + 30 + (i * 40) % (aguaHeight - 60);
                    int tamano = 8 + (i * 3) % 12;
                    g2d.fillOval(bx, by, tamano, tamano);
                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.fillOval(bx + 2, by + 2, tamano / 3, tamano / 3);
                    g2d.setColor(new Color(224, 242, 254, 150));
                }
                
                // Resplandor interior del agua
                RadialGradientPaint resplandorAgua = new RadialGradientPaint(
                    new Point2D.Float(tanqueX + tanqueWidth / 2, aguaY + aguaHeight / 2),
                    tanqueWidth / 2,
                    new float[]{0.0f, 0.8f, 1.0f},
                    new Color[]{
                        new Color(103, 232, 249, 100),
                        new Color(6, 182, 212, 50),
                        new Color(6, 182, 212, 0)
                    }
                );
                g2d.setPaint(resplandorAgua);
                g2d.fillRect(tanqueX + margen, aguaY, tanqueWidth - margen * 2, aguaHeight);
                
                g2d.setClip(null);
            }
            
            // Borde exterior brillante del tanque
            g2d.setColor(BORDE_TANQUE);
            g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.draw(tanqueExterior);
            
            // Borde interior
            g2d.setColor(new Color(100, 116, 139));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawRoundRect(tanqueX + margen, tanqueY + margen, 
                             tanqueWidth - margen * 2, tanqueHeight - margen * 2, 15, 15);
            
            // Reflejos metálicos en las esquinas
            g2d.setColor(new Color(255, 255, 255, 180));
            g2d.fillOval(tanqueX + 20, tanqueY + 20, 30, 30);
            g2d.fillOval(tanqueX + tanqueWidth - 50, tanqueY + 20, 30, 30);
            
            // Etiqueta decorativa
            String etiqueta = "TANQUE DE AGUA";
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fm = g2d.getFontMetrics();
            int etiquetaWidth = fm.stringWidth(etiqueta);
            
            GradientPaint gpEtiqueta = new GradientPaint(
                tanqueX, tanqueY - 35, ACENTO,
                tanqueX + etiquetaWidth + 30, tanqueY - 20, new Color(99, 102, 241)
            );
            g2d.setPaint(gpEtiqueta);
            RoundRectangle2D rectEtiqueta = new RoundRectangle2D.Double(
                tanqueX + (tanqueWidth - etiquetaWidth - 30) / 2, tanqueY - 35, 
                etiquetaWidth + 30, 25, 12, 12
            );
            g2d.fill(rectEtiqueta);
            
            g2d.setColor(new Color(255, 255, 255, 220));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(rectEtiqueta);
            
            g2d.setColor(TEXTO);
            g2d.drawString(etiqueta, tanqueX + (tanqueWidth - etiquetaWidth) / 2, tanqueY - 16);
            
            // Indicadores de flujo (flechas)
            dibujarIndicadorFlujo(g2d, tanqueX + tanqueWidth / 2 - 60, tanqueY - 60, true); // Entrada
            dibujarIndicadorFlujo(g2d, tanqueX + tanqueWidth / 2 + 60, tanqueY + tanqueHeight + 30, false); // Salida
            
            actualizarPorcentaje();
            actualizarIndicadoresSemaforo();
        }
        
        private void dibujarIndicadorFlujo(Graphics2D g2d, int x, int y, boolean esEntrada) {
            // Círculo de fondo
            GradientPaint gp = new GradientPaint(
                x - 15, y - 15, 
                esEntrada ? new Color(34, 197, 94) : new Color(239, 68, 68),
                x + 15, y + 15,
                esEntrada ? new Color(22, 163, 74) : new Color(220, 38, 38)
            );
            g2d.setPaint(gp);
            g2d.fillOval(x - 15, y - 15, 30, 30);
            
            g2d.setColor(new Color(255, 255, 255, 200));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - 15, y - 15, 30, 30);
            
            // Flecha
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (esEntrada) {
                // Flecha hacia abajo
                g2d.drawLine(x, y - 8, x, y + 8);
                g2d.drawLine(x, y + 8, x - 5, y + 3);
                g2d.drawLine(x, y + 8, x + 5, y + 3);
            } else {
                // Flecha hacia arriba
                g2d.drawLine(x, y + 8, x, y - 8);
                g2d.drawLine(x, y - 8, x - 5, y - 3);
                g2d.drawLine(x, y - 8, x + 5, y - 3);
            }
        }
    }

    public void actualizarPorcentaje() {
        int nivel = tanque.getNivelActual();
        int porcentajeTotal = nivel * 5;
        porcentaje.setText(porcentajeTotal + "%");

        if (porcentajeTotal < 30) {
            porcentaje.setForeground(new Color(239, 68, 68)); // Rojo
        } else if (porcentajeTotal < 70) {
            porcentaje.setForeground(new Color(251, 191, 36)); // Amarillo
        } else {
            porcentaje.setForeground(new Color(34, 197, 94)); // Verde
        }
    }

    private void actualizarIndicadoresSemaforo() {
        if (tanqueSemaforo != null && lblItems != null && lblEspacios != null) {
            int nivel = tanqueSemaforo.getNivelActual();
            int capacidad = tanqueSemaforo.getCapacidad();
            lblItems.setText("Items: " + nivel);
            lblEspacios.setText("Espacios: " + (capacidad - nivel));
        }
    }
}
