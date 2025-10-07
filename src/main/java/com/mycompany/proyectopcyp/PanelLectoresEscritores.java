package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class PanelLectoresEscritores extends JPanel {
    private final Pizarra pizarra;
    private final List<Lector> lectores;
    private final List<Escritor> escritores;
    
    // Paleta de colores vibrante y moderna
    private static final Color FONDO = new Color(17, 24, 39);
    private static final Color PIZARRA_FONDO = new Color(31, 41, 55);
    private static final Color PIZARRA_MARCO = new Color(79, 70, 229);
    private static final Color PIZARRA_TEXTO = new Color(167, 243, 208);
    private static final Color ESPERANDO = new Color(156, 163, 175);
    private static final Color LEYENDO = new Color(56, 189, 248);
    private static final Color ESCRIBIENDO = new Color(236, 72, 153);
    private static final Color TEXTO_CLARO = new Color(243, 244, 246);
    private static final Color TEXTO_OSCURO = new Color(17, 24, 39);
    private static final Color BRILLO = new Color(255, 255, 255, 200);
    private static final Color ACENTO = new Color(59, 130, 246);
    private static final Color SOMBRA = new Color(0, 0, 0, 80);
    
    public PanelLectoresEscritores(Pizarra pizarra, List<Lector> lectores, List<Escritor> escritores, TipoSimulacion tipo) {
        this.pizarra = pizarra;
        this.lectores = lectores;
        this.escritores = escritores;
        setBackground(FONDO);
        setLayout(null);
        
        if(tipo == TipoSimulacion.LECTORES_ESCRITORES_MUTEX){
            JLabel titulo = new JLabel("Mutex");
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
            titulo.setForeground(ACENTO);
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            titulo.setBounds(0, 0, 450, 100);
            this.add(titulo);
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        dibujarPizarra(g2d);
        
        // Dibuja a los escritores
        for (int i = 0; i < escritores.size(); i++) {
            dibujarActor(g2d, "E" + (i+1), escritores.get(i).getEstado(), 80 + i * 120, 80, true);
        }
        
        // Dibuja a los lectores
        for (int i = 0; i < lectores.size(); i++) {
            dibujarActor(g2d, "L" + (i+1), lectores.get(i).getEstado(), 80 + i * 80, 400, false);
        }
    }
    
    private void dibujarPizarra(Graphics2D g2d) {
        int x = 50, y = 150, ancho = 320, alto = 150;
        
        // Resplandor exterior de la pizarra
        for (int i = 6; i > 0; i--) {
            int alpha = 20 * i;
            g2d.setColor(new Color(79, 70, 229, alpha));
            int offset = i * 4;
            g2d.fillRoundRect(x - offset, y - offset, ancho + offset * 2, alto + offset * 2, 20, 20);
        }
        
        // Sombra de la pizarra
        g2d.setColor(SOMBRA);
        g2d.fillRoundRect(x + 5, y + 5, ancho, alto, 15, 15);
        
        // Fondo de la pizarra con gradiente
        GradientPaint gpFondo = new GradientPaint(x, y, PIZARRA_FONDO, 
                                                   x + ancho, y + alto, new Color(55, 65, 81));
        g2d.setPaint(gpFondo);
        RoundRectangle2D pizarral = new RoundRectangle2D.Double(x, y, ancho, alto, 15, 15);
        g2d.fill(pizarral);
        
        // Marco exterior metálico
        g2d.setColor(new Color(100, 116, 139));
        g2d.setStroke(new BasicStroke(8));
        g2d.draw(pizarral);
        
        // Marco interior de neón
        g2d.setColor(PIZARRA_MARCO);
        g2d.setStroke(new BasicStroke(4));
        g2d.draw(new RoundRectangle2D.Double(x + 4, y + 4, ancho - 8, alto - 8, 12, 12));
        
        // Efecto de brillo en las esquinas
        g2d.setColor(BRILLO);
        g2d.fillOval(x + 10, y + 10, 20, 20);
        g2d.fillOval(x + ancho - 30, y + 10, 20, 20);
        
        // Texto de la pizarra con efecto de neón
        String texto = pizarra.getTexto();
        g2d.setFont(new Font("Consolas", Font.BOLD, 42));
        FontMetrics fm = g2d.getFontMetrics();
        int textoX = x + (ancho - fm.stringWidth(texto)) / 2;
        int textoY = y + (alto + fm.getAscent()) / 2 - 5;
        
        // Resplandor del texto (efecto neón)
        for (int i = 4; i > 0; i--) {
            int alpha = 60 * i;
            g2d.setColor(new Color(167, 243, 208, alpha));
            g2d.drawString(texto, textoX + i, textoY + i);
        }
        
        // Texto principal
        g2d.setColor(PIZARRA_TEXTO);
        g2d.drawString(texto, textoX, textoY);
        
        // Decoración: líneas de cuadrícula sutiles
        g2d.setColor(new Color(75, 85, 99, 40));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 1; i < 4; i++) {
            int lineaY = y + (alto * i / 4);
            g2d.drawLine(x + 10, lineaY, x + ancho - 10, lineaY);
        }
        
        // Etiqueta "PIZARRA"
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String etiqueta = "PIZARRA";
        int etiquetaWidth = g2d.getFontMetrics().stringWidth(etiqueta);
        
        GradientPaint gpEtiqueta = new GradientPaint(x + 10, y - 25, PIZARRA_MARCO, 
                                                      x + 10 + etiquetaWidth + 20, y - 10, new Color(99, 102, 241));
        g2d.setPaint(gpEtiqueta);
        RoundRectangle2D rectEtiqueta = new RoundRectangle2D.Double(x + 10, y - 25, etiquetaWidth + 20, 20, 10, 10);
        g2d.fill(rectEtiqueta);
        
        g2d.setColor(BRILLO);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(rectEtiqueta);
        
        g2d.setColor(TEXTO_CLARO);
        g2d.drawString(etiqueta, x + 20, y - 11);
    }
    
    private void dibujarActor(Graphics2D g2d, String nombre, EstadoLectorEscritor estado, int x, int y, boolean esEscritor) {
        Color colorEstado;
        Color colorBorde;
        String estadoTexto;
        String emoji;
        
        switch (estado) {
            case ESPERANDO:
                colorEstado = ESPERANDO;
                colorBorde = new Color(107, 114, 128);
                estadoTexto = "Esperando";
                emoji = "⏳";
                break;
            case LEYENDO:
                colorEstado = LEYENDO;
                colorBorde = new Color(14, 165, 233);
                estadoTexto = "Leyendo";
                emoji = "👁";
                break;
            case ESCRIBIENDO:
                colorEstado = ESCRIBIENDO;
                colorBorde = new Color(219, 39, 119);
                estadoTexto = "Escribiendo";
                emoji = "✍";
                break;
            default:
                colorEstado = ESPERANDO;
                colorBorde = new Color(107, 114, 128);
                estadoTexto = "Inactivo";
                emoji = "💤";
                break;
        }
        
        // Resplandor del actor
        RadialGradientPaint resplandor = new RadialGradientPaint(
            new Point2D.Float(x + 30, y + 30),
            50,
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 120), 
                        new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 0)}
        );
        g2d.setPaint(resplandor);
        g2d.fillOval(x - 15, y - 15, 90, 90);
        
        // Forma del actor - hexágono para escritores, círculo para lectores
        if (esEscritor) {
            // Hexágono para escritores
            int[] xPoints = new int[6];
            int[] yPoints = new int[6];
            int radio = 30;
            for (int i = 0; i < 6; i++) {
                double angulo = Math.PI / 6 + (Math.PI * i / 3);
                xPoints[i] = (int)(x + 30 + radio * Math.cos(angulo));
                yPoints[i] = (int)(y + 30 + radio * Math.sin(angulo));
            }
            
            // Sombra
            g2d.setColor(SOMBRA);
            int[] xShadow = new int[6];
            int[] yShadow = new int[6];
            for (int i = 0; i < 6; i++) {
                xShadow[i] = xPoints[i] + 3;
                yShadow[i] = yPoints[i] + 3;
            }
            g2d.fillPolygon(xShadow, yShadow, 6);
            
            // Cuerpo con gradiente
            GradientPaint gpActor = new GradientPaint(x, y, colorEstado, x + 60, y + 60, colorBorde);
            g2d.setPaint(gpActor);
            g2d.fillPolygon(xPoints, yPoints, 6);
            
            // Borde
            g2d.setColor(colorBorde);
            g2d.setStroke(new BasicStroke(4));
            g2d.drawPolygon(xPoints, yPoints, 6);
        } else {
            // Círculo para lectores
            g2d.setColor(SOMBRA);
            g2d.fillOval(x + 3, y + 3, 60, 60);
            
            GradientPaint gpActor = new GradientPaint(x, y, colorEstado, x + 60, y + 60, colorBorde);
            g2d.setPaint(gpActor);
            g2d.fillOval(x, y, 60, 60);
            
            g2d.setColor(colorBorde);
            g2d.setStroke(new BasicStroke(4));
            g2d.drawOval(x, y, 60, 60);
        }
        
        // Brillo superior
        g2d.setColor(BRILLO);
        g2d.fillOval(x + 15, y + 10, 15, 15);
        
        // Nombre del actor
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));
        FontMetrics fm = g2d.getFontMetrics();
        int nombreWidth = fm.stringWidth(nombre);
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(nombre, x + 30 - nombreWidth / 2 + 1, y + 38);
        g2d.setColor(TEXTO_CLARO);
        g2d.drawString(nombre, x + 30 - nombreWidth / 2, y + 37);
        
        // Etiqueta de estado con emoji
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String estadoCompleto = emoji + " " + estadoTexto;
        fm = g2d.getFontMetrics();
        int estadoWidth = fm.stringWidth(estadoCompleto);
        int estadoY = y + 75;
        
        // Fondo de la etiqueta con gradiente
        GradientPaint gpEtiqueta = new GradientPaint(
            x + 30 - estadoWidth / 2 - 8, estadoY - 12,
            new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 240),
            x + 30 + estadoWidth / 2 + 8, estadoY + 2,
            colorBorde
        );
        g2d.setPaint(gpEtiqueta);
        RoundRectangle2D etiqueta = new RoundRectangle2D.Double(
            x + 30 - estadoWidth / 2 - 8, estadoY - 12, estadoWidth + 16, 18, 18, 18
        );
        g2d.fill(etiqueta);
        
        // Borde de la etiqueta
        g2d.setColor(BRILLO);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(etiqueta);
        
        // Texto del estado
        g2d.setColor(TEXTO_CLARO);
        g2d.drawString(estadoCompleto, x + 30 - estadoWidth / 2, estadoY);
        
        // Indicador de actividad (pulso animado para activos)
        if (estado == EstadoLectorEscritor.LEYENDO || estado == EstadoLectorEscritor.ESCRIBIENDO) {
            g2d.setColor(new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 150));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x - 5, y - 5, 70, 70);
            g2d.setColor(new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 80));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - 10, y - 10, 80, 80);
        }
    }
}