package proyecto_3_corte;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class Vertice {

    private static final int D = 30;
    private static final Color CONTORNO = new Color(30, 41, 46);
    private static final Color DETALLE = new Color(235, 241, 244);
    private static final Color LED = new Color(46, 204, 113);

    private int x, y;
    private String nombreV;
    private Color colorOriginal, color;
    private boolean visitado;
    private boolean marcado;
    private String tipoDispositivo;

    public Vertice(int x, int y, int i, Color color) {
        this(x, y, i, color, "Router");
    }

    public Vertice(int x, int y, int i, Color color, String tipoDispositivo) {
        this.x = x;
        this.y = y;
        this.nombreV = Character.toString((char) ('A' + i));
        this.colorOriginal = color;
        this.color = color;
        this.visitado = false;
        this.marcado = false;
        setTipoDispositivo(tipoDispositivo);
    }

    public void pintaVertice(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if ("Switch".equals(tipoDispositivo)) {
            pintaSwitch(g2);
        } else if ("Servidor".equals(tipoDispositivo)) {
            pintaServidor(g2);
        } else {
            pintaRouter(g2);
        }

        pintaEtiqueta(g2);
        g2.dispose();
    }

    private void pintaRouter(Graphics2D g) {
        int cx = getX();
        int cy = getY();
        Color base = getColor();

        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g.setColor(base.darker());
        g.fillOval(cx - 12, cy + 1, 24, 9);
        g.setColor(base);
        g.fillRect(cx - 12, cy - 9, 24, 11);
        g.fillOval(cx - 12, cy + 1, 24, 9);
        g.setColor(base.brighter());
        g.fillOval(cx - 12, cy - 13, 24, 9);

        g.setColor(CONTORNO);
        g.drawOval(cx - 12, cy - 13, 24, 9);
        g.drawLine(cx - 12, cy - 9, cx - 12, cy + 5);
        g.drawLine(cx + 12, cy - 9, cx + 12, cy + 5);
        g.drawArc(cx - 12, cy + 1, 24, 9, 180, 180);

        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Color.WHITE);
        dibujaFlecha(g, cx - 7, cy - 8, cx + 7, cy - 8);
        dibujaFlecha(g, cx, cy - 12, cx, cy - 5);
        g.setColor(DETALLE);
        g.drawOval(cx - 3, cy + 3, 6, 3);
    }

    private void pintaSwitch(Graphics2D g) {
        int cx = getX();
        int cy = getY();
        Color base = getColor();

        int[] tapaX = {cx - 13, cx - 5, cx + 13, cx + 5};
        int[] tapaY = {cy - 2, cy - 10, cy - 10, cy - 2};
        int[] frenteX = {cx - 13, cx + 5, cx + 5, cx - 13};
        int[] frenteY = {cy - 2, cy - 2, cy + 8, cy + 8};
        int[] lateralX = {cx + 5, cx + 13, cx + 13, cx + 5};
        int[] lateralY = {cy - 2, cy - 10, cy, cy + 8};

        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g.setColor(base.darker());
        g.fillPolygon(frenteX, frenteY, 4);
        g.setColor(base);
        g.fillPolygon(lateralX, lateralY, 4);
        g.setColor(base.brighter());
        g.fillPolygon(tapaX, tapaY, 4);

        g.setColor(CONTORNO);
        g.drawPolygon(tapaX, tapaY, 4);
        g.drawPolygon(frenteX, frenteY, 4);
        g.drawLine(cx + 5, cy - 2, cx + 13, cy - 10);
        g.drawLine(cx + 13, cy - 10, cx + 13, cy);
        g.drawLine(cx + 13, cy, cx + 5, cy + 8);
        g.drawLine(cx - 13, cy + 8, cx + 5, cy + 8);

        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Color.WHITE);
        dibujaFlecha(g, cx - 9, cy - 8, cx - 1, cy - 8);
        dibujaFlecha(g, cx + 1, cy - 5, cx + 9, cy - 5);
    }

    private void pintaServidor(Graphics2D g) {
        int cx = getX();
        int cy = getY();
        Color base = getColor();

        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g.setColor(base);
        g.fillRoundRect(cx - 10, cy - 14, 20, 28, 6, 6);
        g.setColor(base.brighter());
        g.fillRoundRect(cx - 7, cy - 9, 14, 19, 4, 4);
        g.setColor(base.darker());
        g.fillRoundRect(cx - 10, cy - 14, 20, 4, 4, 4);

        g.setColor(CONTORNO);
        g.drawRoundRect(cx - 10, cy - 14, 20, 28, 6, 6);
        g.drawRoundRect(cx - 7, cy - 9, 14, 19, 4, 4);

        g.setColor(DETALLE);
        for (int i = 0; i < 4; i++) {
            g.fillRoundRect(cx - 5, cy - 5 + i * 4, 10, 2, 2, 2);
        }

        g.setColor(LED);
        g.fillOval(cx + 3, cy - 12, 4, 4);
        g.setColor(CONTORNO);
        g.drawOval(cx + 3, cy - 12, 4, 4);
    }

    private void pintaEtiqueta(Graphics2D g) {
        String nombre = getNombreV();
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics medidas = g.getFontMetrics();
        int ancho = medidas.stringWidth(nombre);
        int alto = medidas.getAscent();
        int tx = getX() - ancho / 2;
        int ty = getY() - 18;

        g.setColor(new Color(255, 255, 255, 225));
        g.fillRoundRect(tx - 4, ty - alto, ancho + 8, alto + 4, 8, 8);
        g.setColor(CONTORNO);
        g.drawString(nombre, tx, ty);
    }

    private void dibujaFlecha(Graphics2D g, int x1, int y1, int x2, int y2) {
        g.drawLine(x1, y1, x2, y2);
        dibujaPunta(g, x1, y1, x2, y2);
        dibujaPunta(g, x2, y2, x1, y1);
    }

    private void dibujaPunta(Graphics2D g, int x, int y, int desdeX, int desdeY) {
        double angulo = Math.atan2(y - desdeY, x - desdeX);
        int largo = 3;
        int ax = (int) Math.round(x - largo * Math.cos(angulo - Math.PI / 6));
        int ay = (int) Math.round(y - largo * Math.sin(angulo - Math.PI / 6));
        int bx = (int) Math.round(x - largo * Math.cos(angulo + Math.PI / 6));
        int by = (int) Math.round(y - largo * Math.sin(angulo + Math.PI / 6));
        g.drawLine(x, y, ax, ay);
        g.drawLine(x, y, bx, by);
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String getNombreV() {
        return nombreV;
    }

    public Color getColorOriginal() {
        return colorOriginal;
    }

    public void setColorOriginal(Color colorOriginal) {
        this.colorOriginal = colorOriginal;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public static int getD() {
        return D;
    }

    public String getTipoDispositivo() {
        return tipoDispositivo;
    }

    public void setTipoDispositivo(String tipoDispositivo) {
        if ("Switch".equals(tipoDispositivo) || "Servidor".equals(tipoDispositivo)) {
            this.tipoDispositivo = tipoDispositivo;
        } else {
            this.tipoDispositivo = "Router";
        }
    }
    public boolean isVisitado() {
        return visitado;
    }

    public void setVisitado(boolean visitado) {
        this.visitado = visitado;
    }

    public boolean isMarcado() {
        return marcado;
    }

    public void setMarcado(boolean marcado) {
        this.marcado = marcado;
    }
}