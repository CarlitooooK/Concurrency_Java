package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class PanelTacos extends JPanel {
    private final Object planchaModel;
    private final List<Object> taqueros;
    private final TipoSimulacion tipo;

    // Paleta de colores tipo taquería moderna
    private static final Color FONDO = new Color(255, 243, 224);
    private static final Color PLANCHA_BASE = new Color(52, 58, 64);
    private static final Color PLANCHA_CALIENTE = new Color(239, 68, 68);
    private static final Color PUESTO_PREPARANDO = new Color(34, 197, 94);
    private static final Color PUESTO_ESPERANDO = new Color(251, 146, 60);
    private static final Color TORTILLA = new Color(245, 222, 179);
    private static final Color CARNE = new Color(139, 69, 19);
    private static final Color SALSA = new Color(220, 38, 38);
    private static final Color TEXTO = new Color(30, 41, 59);
    private static final Color ACENTO = new Color(234, 88, 12);
    private static final Color SOMBRA = new Color(0, 0, 0, 80);
    private static final Color VAPOR = new Color(255, 255, 255, 120);
    private static final Color BRILLO = new Color(255, 255, 255, 200);

    public PanelTacos(Object planchaModel, List<Object> taqueros, TipoSimulacion tipo) {
        this.planchaModel = planchaModel;
        this.taqueros = taqueros;
        this.tipo = tipo;
        setBackground(FONDO);
        setLayout(null);

        if(tipo == TipoSimulacion.TACOS_MUTEX){
            JLabel titulo = new JLabel("Mutex");
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
            titulo.setForeground(ACENTO);
            titulo.setBounds(0, 0, 450, 60);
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

        dibujarPlancha(g2d);

        // Obtiene los ingredientes según el modelo de plancha
        IngredienteTaco ing1, ing2;
        if (tipo == TipoSimulacion.TACOS_MUTEX) {
            ing1 = ((PlanchaSegura) planchaModel).getIngrediente1();
            ing2 = ((PlanchaSegura) planchaModel).getIngrediente2();
        } else {
            ing1 = ((Plancha) planchaModel).getIngrediente1();
            ing2 = ((Plancha) planchaModel).getIngrediente2();
        }
        
        // Dibuja los ingredientes en la plancha
        dibujarIngrediente(g2d, ing1, 120, 220);
        dibujarIngrediente(g2d, ing2, 250, 220);

        // Dibuja los 3 puestos de taqueros
        for (int i = 0; i < taqueros.size(); i++) {
            Object taqueroObj = taqueros.get(i);
            int x = 50 + i * 120;

            // Obtiene el estado y el ingrediente del taquero
            EstadoTaquero estado;
            IngredienteTaco ingrediente;
            if (tipo == TipoSimulacion.TACOS_MUTEX) {
                TaqueroSeguro taquero = (TaqueroSeguro) taqueroObj;
                estado = taquero.getEstado();
                ingrediente = taquero.getMiIngrediente();
            } else {
                Taquero taquero = (Taquero) taqueroObj;
                estado = taquero.getEstado();
                ingrediente = taquero.getMiIngrediente();
            }

            dibujarPuestoTaquero(g2d, x, 50, estado, ingrediente, i + 1);
        }
    }

    private void dibujarPlancha(Graphics2D g2d) {
        int x = 50, y = 200, ancho = 320, alto = 100;
        
        // Sombra de la plancha
        g2d.setColor(SOMBRA);
        g2d.fillRoundRect(x + 5, y + 5, ancho, alto, 15, 15);
        
        // Base de la plancha con gradiente metálico
        GradientPaint gpPlancha = new GradientPaint(
            x, y, PLANCHA_BASE,
            x + ancho, y + alto, new Color(73, 80, 87)
        );
        g2d.setPaint(gpPlancha);
        RoundRectangle2D plancha = new RoundRectangle2D.Double(x, y, ancho, alto, 15, 15);
        g2d.fill(plancha);
        
        // Textura de plancha caliente (líneas)
        g2d.setColor(new Color(73, 80, 87));
        g2d.setStroke(new BasicStroke(3));
        for (int i = 0; i < 8; i++) {
            int lineaX = x + 20 + i * 40;
            g2d.drawLine(lineaX, y + 10, lineaX, y + alto - 10);
        }
        
        // Borde brillante
        g2d.setColor(new Color(134, 142, 150));
        g2d.setStroke(new BasicStroke(5));
        g2d.draw(plancha);
        
        // Efecto de calor/vapor
        g2d.setColor(VAPOR);
        for (int i = 0; i < 6; i++) {
            int vaporX = x + 40 + i * 50;
            g2d.fillOval(vaporX, y - 15 - (i % 3) * 8, 15, 25);
            g2d.fillOval(vaporX + 10, y - 25 - (i % 2) * 10, 12, 20);
        }
        
        // Indicadores de calor (círculos rojos)
        for (int i = 0; i < 4; i++) {
            int indicadorX = x + 60 + i * 70;
            
            // Resplandor
            RadialGradientPaint resplandor = new RadialGradientPaint(
                new Point2D.Float(indicadorX, y + alto + 15),
                15,
                new float[]{0.0f, 1.0f},
                new Color[]{new Color(239, 68, 68, 150), new Color(239, 68, 68, 0)}
            );
            g2d.setPaint(resplandor);
            g2d.fillOval(indicadorX - 15, y + alto + 5, 30, 30);
            
            // Indicador
            GradientPaint gpIndicador = new GradientPaint(
                indicadorX - 8, y + alto + 10, PLANCHA_CALIENTE,
                indicadorX + 8, y + alto + 20, new Color(185, 28, 28)
            );
            g2d.setPaint(gpIndicador);
            g2d.fillOval(indicadorX - 8, y + alto + 10, 16, 16);
            
            // Brillo
            g2d.setColor(BRILLO);
            g2d.fillOval(indicadorX - 3, y + alto + 12, 6, 6);
        }
        
        // Etiqueta "PLANCHA"
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
        String etiqueta = "🔥 PLANCHA CALIENTE";
        FontMetrics fm = g2d.getFontMetrics();
        int etiquetaWidth = fm.stringWidth(etiqueta);
        
        GradientPaint gpEtiqueta = new GradientPaint(
            x, y - 30, ACENTO,
            x + etiquetaWidth + 20, y - 15, new Color(251, 146, 60)
        );
        g2d.setPaint(gpEtiqueta);
        RoundRectangle2D rectEtiqueta = new RoundRectangle2D.Double(
            x + (ancho - etiquetaWidth - 20) / 2, y - 30, 
            etiquetaWidth + 20, 22, 11, 11
        );
        g2d.fill(rectEtiqueta);
        
        g2d.setColor(BRILLO);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(rectEtiqueta);
        
        g2d.setColor(Color.WHITE);
        g2d.drawString(etiqueta, x + (ancho - etiquetaWidth) / 2, y - 13);
    }

    private void dibujarPuestoTaquero(Graphics2D g2d, int x, int y, EstadoTaquero estado, 
                                       IngredienteTaco ingrediente, int numero) {
        int ancho = 80, alto = 100;
        
        // Color según estado
        Color colorPuesto = (estado == EstadoTaquero.PREPARANDO) ? PUESTO_PREPARANDO : PUESTO_ESPERANDO;
        Color colorBorde = (estado == EstadoTaquero.PREPARANDO) ? 
            new Color(22, 163, 74) : new Color(234, 88, 12);
        
        // Sombra del puesto
        g2d.setColor(SOMBRA);
        g2d.fillRoundRect(x + 3, y + 3, ancho, alto, 12, 12);
        
        // Resplandor si está preparando
        if (estado == EstadoTaquero.PREPARANDO) {
            for (int i = 3; i > 0; i--) {
                int alpha = 50 * i;
                g2d.setColor(new Color(34, 197, 94, alpha));
                int offset = i * 4;
                g2d.fillRoundRect(x - offset, y - offset, ancho + offset * 2, alto + offset * 2, 15, 15);
            }
        }
        
        // Cuerpo del puesto con gradiente
        GradientPaint gpPuesto = new GradientPaint(
            x, y, colorPuesto,
            x + ancho, y + alto, colorBorde
        );
        g2d.setPaint(gpPuesto);
        RoundRectangle2D puesto = new RoundRectangle2D.Double(x, y, ancho, alto, 12, 12);
        g2d.fill(puesto);
        
        // Borde
        g2d.setColor(colorBorde);
        g2d.setStroke(new BasicStroke(4));
        g2d.draw(puesto);
        
        // Número del taquero
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString("#" + numero, x + 18, y + 45);
        g2d.setColor(Color.WHITE);
        g2d.drawString("#" + numero, x + 16, y + 43);
        
        // Icono de estado
        String emoji = (estado == EstadoTaquero.PREPARANDO) ? "🌮" : "⏳";
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        g2d.drawString(emoji, x + 28, y + 80);
        
        // Etiqueta del ingrediente
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String nombreIng = obtenerNombreIngrediente(ingrediente);
        FontMetrics fm = g2d.getFontMetrics();
        int ingWidth = fm.stringWidth(nombreIng);
        
        g2d.setColor(new Color(255, 255, 255, 230));
        RoundRectangle2D etiquetaIng = new RoundRectangle2D.Double(
            x + (ancho - ingWidth - 12) / 2, y + alto + 8, 
            ingWidth + 12, 18, 9, 9
        );
        g2d.fill(etiquetaIng);
        
        g2d.setColor(colorBorde);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(etiquetaIng);
        
        g2d.setColor(TEXTO);
        g2d.drawString(nombreIng, x + (ancho - ingWidth) / 2, y + alto + 21);
    }

    private void dibujarIngrediente(Graphics2D g2d, IngredienteTaco ing, int x, int y) {
        if (ing == null || ing == IngredienteTaco.NADA) return;

        // Sombra del ingrediente
        g2d.setColor(new Color(0, 0, 0, 60));
        
        switch (ing) {
            case TORTILLA -> {
                g2d.fill(new Ellipse2D.Double(x + 2, y + 2, 40, 40));
                
                // Gradiente para tortilla
                RadialGradientPaint gpTortilla = new RadialGradientPaint(
                    new Point2D.Float(x + 20, y + 20),
                    25,
                    new float[]{0.0f, 0.7f, 1.0f},
                    new Color[]{new Color(255, 239, 213), TORTILLA, new Color(222, 184, 135)}
                );
                g2d.setPaint(gpTortilla);
                Ellipse2D tortilla = new Ellipse2D.Double(x, y, 40, 40);
                g2d.fill(tortilla);
                
                // Textura de tortilla (manchitas)
                g2d.setColor(new Color(205, 175, 149, 150));
                for (int i = 0; i < 6; i++) {
                    int mx = x + 10 + (i % 3) * 10;
                    int my = y + 10 + (i / 3) * 15;
                    g2d.fillOval(mx, my, 4, 4);
                }
                
                g2d.setColor(new Color(139, 90, 43));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(tortilla);
            }
            case CARNE -> {
                g2d.fillRect(x + 2, y + 2, 40, 40);
                
                // Gradiente para carne
                GradientPaint gpCarne = new GradientPaint(
                    x, y, CARNE,
                    x + 40, y + 40, new Color(101, 52, 14)
                );
                g2d.setPaint(gpCarne);
                RoundRectangle2D carne = new RoundRectangle2D.Double(x, y, 40, 40, 8, 8);
                g2d.fill(carne);
                
                // Textura de carne (líneas)
                g2d.setColor(new Color(101, 52, 14));
                g2d.setStroke(new BasicStroke(2));
                for (int i = 0; i < 4; i++) {
                    g2d.drawLine(x + 5 + i * 10, y + 5, x + 10 + i * 10, y + 35);
                }
                
                // Brillo graso
                g2d.setColor(new Color(255, 255, 255, 120));
                g2d.fillOval(x + 8, y + 8, 12, 12);
                
                g2d.setColor(new Color(69, 39, 14));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(carne);
            }
            case SALSA -> {
                g2d.fill(new Ellipse2D.Double(x + 7, y + 7, 30, 30));
                
                // Gradiente para salsa
                RadialGradientPaint gpSalsa = new RadialGradientPaint(
                    new Point2D.Float(x + 20, y + 20),
                    20,
                    new float[]{0.0f, 1.0f},
                    new Color[]{new Color(248, 113, 113), SALSA}
                );
                g2d.setPaint(gpSalsa);
                Ellipse2D salsa = new Ellipse2D.Double(x + 5, y + 5, 30, 30);
                g2d.fill(salsa);
                
                // Brillo de salsa
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillOval(x + 12, y + 10, 10, 10);
                
                // Gotas pequeñas alrededor
                g2d.setColor(new Color(220, 38, 38, 200));
                for (int i = 0; i < 4; i++) {
                    double angulo = Math.PI * i / 2;
                    int gx = (int)(x + 20 + 18 * Math.cos(angulo));
                    int gy = (int)(y + 20 + 18 * Math.sin(angulo));
                    g2d.fillOval(gx, gy, 4, 4);
                }
                
                g2d.setColor(new Color(185, 28, 28));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(salsa);
            }
        }
    }
    
    private String obtenerNombreIngrediente(IngredienteTaco ing) {
        switch (ing) {
            case TORTILLA: return "TORTILLA";
            case CARNE: return "CARNE";
            case SALSA: return "SALSA";
            default: return "NADA";
        }
    }
}