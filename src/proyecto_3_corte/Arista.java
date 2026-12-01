/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyecto_3_corte;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Arista {

    private final Vertice v1;
    private final Vertice v2;
    private final String nombreA;
    private Color color;

    public Arista(Vertice v1, Vertice v2, Color color) {
        this.v1 = v1;
        this.v2 = v2;
        this.nombreA = v1.getNombreV() + v2.getNombreV();
        this.color = color;
    }

    public void pintaArista(Graphics2D g) {
        g.setColor(getColor());
        g.setStroke(new BasicStroke(3));
        g.drawLine(getV1().getX(), getV1().getY(), getV2().getX(), getV2().getY());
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
}
