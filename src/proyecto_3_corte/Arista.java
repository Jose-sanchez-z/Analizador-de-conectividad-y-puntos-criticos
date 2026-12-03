package proyecto_3_corte;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Arista {

    private static final Color COLOR_CONTINGENCIA = new Color(46, 204, 113);
    private static final float[] PATRON_CONTINGENCIA = {8f, 6f};

    private final Vertice v1;
    private final Vertice v2;
    private final String nombreA;
    private Color color;
    private boolean contingencia;

    public Arista(Vertice v1, Vertice v2, Color color) {
        this.v1 = v1;
        this.v2 = v2;
        this.nombreA = v1.getNombreV() + v2.getNombreV();
        this.color = color;
        this.contingencia = false;
    }

    public void pintaArista(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (contingencia) {
            g2.setColor(COLOR_CONTINGENCIA);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, PATRON_CONTINGENCIA, 0f));
        } else {
            g2.setColor(getColor());
            g2.setStroke(new BasicStroke(3f));
        }
        g2.drawLine(getV1().getX(), getV1().getY(), getV2().getX(), getV2().getY());
        g2.dispose();
    }

    public Vertice getV1() {
        return v1;
    }

    public Vertice getV2() {
        return v2;
    }

    public String getNombreA() {
        return nombreA;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public boolean isContingencia() {
        return contingencia;
    }

    public void setContingencia(boolean contingencia) {
        this.contingencia = contingencia;
    }
}