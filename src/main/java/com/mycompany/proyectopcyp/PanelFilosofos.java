package com.mycompany.proyectopcyp;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class PanelFilosofos extends JPanel {
    private static final int NUM_FILOSOFOS = 5;
    private final List<Filosofo> filosofos;
    
    private final TenedorInterface[] tenedores;

    // Paleta de colores renovada - tonos más vibrantes
    private static final Color FONDO = new Color(15, 23, 42);
    private static final Color MESA = new Color(30, 41, 59);
    private static final Color MESA_BORDE = new Color(71, 85, 105);
    private static final Color PASTA = new Color(234, 179, 8);
    private static final Color PASTA_BORDE = new Color(202, 138, 4);
    private static final Color PLATO = new Color(241, 245, 249);
    private static final Color PLATO_BORDE = new Color(203, 213, 225);
    private static final Color PENSANDO = new Color(139, 92, 246);
    private static final Color HAMBRIENTO = new Color(236, 72, 153);
    private static final Color COMIENDO = new Color(20, 184, 166);
    private static final Color INICIAL = new Color(100, 116, 139);
    private static final Color TENEDOR_LIBRE = new Color(148, 163, 184);
    private static final Color TENEDOR_OCUPADO = new Color(248, 113, 113);
    private static final Color TEXTO = new Color(241, 245, 249);
    private static final Color TEXTO_OSCURO = new Color(15, 23, 42);
    private static final Color BRILLO = new Color(255, 255, 255, 180);
    private static final Color ACENTO = new Color(59, 130, 246);

    public PanelFilosofos(List<Filosofo> filosofos, TenedorInterface[] tenedores, TipoSimulacion tipo) {
        this.filosofos = filosofos;
        this.tenedores = tenedores;

        setBackground(FONDO);
        setLayout(new BorderLayout());

        if (tipo == TipoSimulacion.FILOSOFOS_MUTEX) {
            JLabel titulo = new JLabel("Mutex");
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
            titulo.setForeground(ACENTO);
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            this.add(titulo, BorderLayout.NORTH);
        }
        if (tipo == TipoSimulacion.FILOSOFOS_SEMAFORO) {
            JLabel titulo = new JLabel("Semaforos");
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
            titulo.setForeground(ACENTO);
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            this.add(titulo, BorderLayout.NORTH);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (filosofos == null || filosofos.isEmpty() || filosofos.size() < NUM_FILOSOFOS) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int centroX = getWidth() / 2;
        int centroY = getHeight() / 2;
        int mesaRadio = Math.min(getWidth(), getHeight()) / 3;

        dibujarMesa(g2d, centroX, centroY, mesaRadio);

        // Dibuja los filósofos y sus platos
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            dibujarFilosofoYPlato(g2d, i, centroX, centroY, mesaRadio);
        }

        // Dibuja los tenedores
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            boolean tenedorOcupado = tenedores[i].estaOcupado();
            
            double anguloTenedor = 2 * Math.PI * i / NUM_FILOSOFOS - (Math.PI / NUM_FILOSOFOS);
            dibujarTenedor(g2d, centroX, centroY, mesaRadio, anguloTenedor, tenedorOcupado);
        }
    }

    private void dibujarMesa(Graphics2D g2d, int centroX, int centroY, int mesaRadio) {
        // Resplandor exterior
        for (int i = 5; i > 0; i--) {
            int alpha = 15 * i;
            g2d.setColor(new Color(71, 85, 105, alpha));
            int offset = i * 8;
            g2d.fill(new Ellipse2D.Double(centroX - mesaRadio - offset, centroY - mesaRadio - offset, 
                                           (mesaRadio + offset) * 2, (mesaRadio + offset) * 2));
        }
        
        // Mesa principal con gradiente radial
        RadialGradientPaint radialMesa = new RadialGradientPaint(
            new Point2D.Float(centroX, centroY),
            mesaRadio,
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(51, 65, 85), MESA}
        );
        g2d.setPaint(radialMesa);
        g2d.fill(new Ellipse2D.Double(centroX - mesaRadio, centroY - mesaRadio, 
                                       mesaRadio * 2, mesaRadio * 2));
        
        // Borde brillante de la mesa
        g2d.setColor(MESA_BORDE);
        g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(new Ellipse2D.Double(centroX - mesaRadio, centroY - mesaRadio, 
                                       mesaRadio * 2, mesaRadio * 2));
        
        // Decoración: líneas radiales sutiles
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.setColor(new Color(71, 85, 105, 60));
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            double angulo = 2 * Math.PI * i / NUM_FILOSOFOS;
            int x1 = (int)(centroX + mesaRadio * 0.3 * Math.cos(angulo));
            int y1 = (int)(centroY + mesaRadio * 0.3 * Math.sin(angulo));
            int x2 = (int)(centroX + mesaRadio * 0.95 * Math.cos(angulo));
            int y2 = (int)(centroY + mesaRadio * 0.95 * Math.sin(angulo));
            g2d.drawLine(x1, y1, x2, y2);
        }
        
        // Plato de pasta - forma de estrella/pentágono
        int pastaRadio = mesaRadio / 4;
        int[] xPoints = new int[5];
        int[] yPoints = new int[5];
        for (int i = 0; i < 5; i++) {
            double angulo = Math.PI / 2 + (2 * Math.PI * i / 5);
            xPoints[i] = (int)(centroX + pastaRadio * Math.cos(angulo));
            yPoints[i] = (int)(centroY + pastaRadio * Math.sin(angulo));
        }
        
        // Resplandor de la pasta
        RadialGradientPaint radialPasta = new RadialGradientPaint(
            new Point2D.Float(centroX, centroY),
            pastaRadio * 1.2f,
            new float[]{0.0f, 0.7f, 1.0f},
            new Color[]{new Color(234, 179, 8, 100), new Color(234, 179, 8, 50), new Color(234, 179, 8, 0)}
        );
        g2d.setPaint(radialPasta);
        g2d.fillOval(centroX - pastaRadio - 15, centroY - pastaRadio - 15, (pastaRadio + 15) * 2, (pastaRadio + 15) * 2);
        
        // Pasta con gradiente
        GradientPaint gpPasta = new GradientPaint(centroX - pastaRadio, centroY - pastaRadio, PASTA,
                                                   centroX + pastaRadio, centroY + pastaRadio, PASTA_BORDE);
        g2d.setPaint(gpPasta);
        g2d.fillPolygon(xPoints, yPoints, 5);
        
        // Borde de la pasta
        g2d.setColor(PASTA_BORDE);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawPolygon(xPoints, yPoints, 5);
        
        // Texto "Pasta" con resplandor
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        FontMetrics fm = g2d.getFontMetrics();
        String texto = "PASTA";
        int textoWidth = fm.stringWidth(texto);
        
        g2d.setColor(new Color(234, 179, 8, 150));
        for (int i = 3; i > 0; i--) {
            g2d.drawString(texto, centroX - textoWidth / 2 + i, centroY + 7 + i);
        }
        g2d.setColor(TEXTO_OSCURO);
        g2d.drawString(texto, centroX - textoWidth / 2, centroY + 7);
    }

    private void dibujarFilosofoYPlato(Graphics2D g2d, int i, int centroX, int centroY, int mesaRadio) {
        if (i >= filosofos.size()) return;

        double angulo = 2 * Math.PI * i / NUM_FILOSOFOS;
        int platoRadio = mesaRadio / 7;
        int filosofoRadio = mesaRadio / 3;

        int px = (int) (centroX + mesaRadio * 0.7 * Math.cos(angulo));
        int py = (int) (centroY + mesaRadio * 0.7 * Math.sin(angulo));
        int fx = (int) (centroX + mesaRadio * 1.3 * Math.cos(angulo));
        int fy = (int) (centroY + mesaRadio * 1.3 * Math.sin(angulo));

        // Resplandor del plato
        RadialGradientPaint resplandorPlato = new RadialGradientPaint(
            new Point2D.Float(px, py),
            platoRadio * 1.5f,
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(241, 245, 249, 80), new Color(241, 245, 249, 0)}
        );
        g2d.setPaint(resplandorPlato);
        g2d.fillOval(px - platoRadio - 10, py - platoRadio - 10, (platoRadio + 10) * 2, (platoRadio + 10) * 2);
        
        // Plato - forma hexagonal
        int[] xPlato = new int[6];
        int[] yPlato = new int[6];
        for (int j = 0; j < 6; j++) {
            double anguloHex = Math.PI / 6 + (Math.PI * j / 3);
            xPlato[j] = (int)(px + platoRadio * Math.cos(anguloHex));
            yPlato[j] = (int)(py + platoRadio * Math.sin(anguloHex));
        }
        
        GradientPaint gpPlato = new GradientPaint(px - platoRadio, py - platoRadio, PLATO,
                                                   px + platoRadio, py + platoRadio, PLATO_BORDE);
        g2d.setPaint(gpPlato);
        g2d.fillPolygon(xPlato, yPlato, 6);
        
        g2d.setColor(PLATO_BORDE);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawPolygon(xPlato, yPlato, 6);

        // Estado del filósofo
        EstadoFilosofo estado = filosofos.get(i).getEstado();
        Color colorEstado;
        Color colorBorde;
        String textoEstado;
        String emoji;
        
        switch (estado) {
            case PENSANDO:
                colorEstado = PENSANDO;
                colorBorde = new Color(109, 40, 217);
                textoEstado = "Pensando";
                emoji = "💭";
                break;
            case HAMBRIENTO:
                colorEstado = HAMBRIENTO;
                colorBorde = new Color(219, 39, 119);
                textoEstado = "Hambriento";
                emoji = "🍽";
                break;
            case COMIENDO:
                colorEstado = COMIENDO;
                colorBorde = new Color(13, 148, 136);
                textoEstado = "Comiendo";
                emoji = "🍝";
                break;
            case INICIAL:
            default:
                colorEstado = INICIAL;
                colorBorde = new Color(71, 85, 105);
                textoEstado = "Esperando";
                emoji = "⏳";
                break;
        }
        
        // Resplandor del filósofo
        RadialGradientPaint resplandor = new RadialGradientPaint(
            new Point2D.Float(fx, fy),
            filosofoRadio,
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 100), 
                        new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 0)}
        );
        g2d.setPaint(resplandor);
        g2d.fillOval(fx - filosofoRadio, fy - filosofoRadio, filosofoRadio * 2, filosofoRadio * 2);
        
        // Filósofo - forma octagonal
        int[] xFilo = new int[8];
        int[] yFilo = new int[8];
        for (int j = 0; j < 8; j++) {
            double anguloOct = (2 * Math.PI * j / 8);
            xFilo[j] = (int)(fx + (filosofoRadio / 2) * Math.cos(anguloOct));
            yFilo[j] = (int)(fy + (filosofoRadio / 2) * Math.sin(anguloOct));
        }
        
        GradientPaint gpFilosofo = new GradientPaint(fx - filosofoRadio / 2, fy - filosofoRadio / 2, colorEstado,
                                                      fx + filosofoRadio / 2, fy + filosofoRadio / 2, colorBorde);
        g2d.setPaint(gpFilosofo);
        g2d.fillPolygon(xFilo, yFilo, 8);
        
        g2d.setColor(colorBorde);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawPolygon(xFilo, yFilo, 8);
        
        // Brillo superior
        g2d.setColor(BRILLO);
        g2d.fillOval(fx - 8, fy - 15, 16, 16);
        
        // Identificador del filósofo
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));
        String id = "F" + (i + 1);
        FontMetrics fm = g2d.getFontMetrics();
        int idWidth = fm.stringWidth(id);
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(id, fx - idWidth / 2 + 1, fy + 8);
        g2d.setColor(TEXTO);
        g2d.drawString(id, fx - idWidth / 2, fy + 7);
        
        // Etiqueta de estado con forma de cápsula
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String estadoCompleto = emoji + " " + textoEstado;
        fm = g2d.getFontMetrics();
        int estadoWidth = fm.stringWidth(estadoCompleto);
        int estadoY = fy + (filosofoRadio / 2) + 20;
        
        GradientPaint gpEtiqueta = new GradientPaint(
            fx - estadoWidth / 2 - 8, estadoY - 14,
            new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 230),
            fx + estadoWidth / 2 + 8, estadoY + 4,
            colorBorde
        );
        g2d.setPaint(gpEtiqueta);
        RoundRectangle2D etiqueta = new RoundRectangle2D.Double(
            fx - estadoWidth / 2 - 8, estadoY - 14, estadoWidth + 16, 20, 20, 20
        );
        g2d.fill(etiqueta);
        
        g2d.setColor(BRILLO);
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(etiqueta);
        
        g2d.setColor(TEXTO);
        g2d.drawString(estadoCompleto, fx - estadoWidth / 2, estadoY);
    }
    
    private void dibujarTenedor(Graphics2D g2d, int cx, int cy, int radio, double angulo, boolean ocupado) {
        int len = radio / 5;
        int startRad = radio - len;
        int x1 = (int)(cx + startRad * Math.cos(angulo));
        int y1 = (int)(cy + startRad * Math.sin(angulo));
        int x2 = (int)(cx + (startRad + len) * Math.cos(angulo));
        int y2 = (int)(cy + (startRad + len) * Math.sin(angulo));
        
        Color colorTenedor = ocupado ? TENEDOR_OCUPADO : TENEDOR_LIBRE;
        
        // Resplandor para tenedores ocupados
        if (ocupado) {
            g2d.setColor(new Color(248, 113, 113, 100));
            g2d.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.draw(new Line2D.Double(x1, y1, x2, y2));
        }
        
        // Base del tenedor con gradiente
        GradientPaint gpTenedor = new GradientPaint(x1, y1, colorTenedor, x2, y2, 
            ocupado ? new Color(220, 38, 38) : new Color(100, 116, 139));
        g2d.setPaint(gpTenedor);
        g2d.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(new Line2D.Double(x1, y1, x2, y2));
        
        // Detalle: puntas del tenedor
        int numPuntas = 3;
        double perpAngulo = angulo + Math.PI / 2;
        for (int i = 0; i < numPuntas; i++) {
            double t = 0.7 + (i * 0.15);
            int px = (int)(x1 + (x2 - x1) * t);
            int py = (int)(y1 + (y2 - y1) * t);
            int offset = (i - 1) * 3;
            int px1 = px + (int)(offset * Math.cos(perpAngulo));
            int py1 = py + (int)(offset * Math.sin(perpAngulo));
            int px2 = px1 + (int)(6 * Math.cos(angulo));
            int py2 = py1 + (int)(6 * Math.sin(angulo));
            
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.draw(new Line2D.Double(px1, py1, px2, py2));
        }
        
        g2d.setStroke(new BasicStroke(1));
    }
}