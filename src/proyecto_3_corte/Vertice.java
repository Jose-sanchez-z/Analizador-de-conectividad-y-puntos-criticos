/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyecto_3_corte;

import java.awt.Color;
import java.awt.Graphics2D;

public class Vertice {

    private int x, y;
    private String nombreV;
    private Color colorOriginal, color;
    private static final int D = 20;
    private int peso;
    private String predecesor;
    private boolean visitado;
    private boolean marcado;

    public Vertice(int x, int y, int i, Color color) {
        this.x = x;
        this.y = y;
        this.nombreV = Character.toString((char) ('A' + i));
        this.colorOriginal = color;
        this.color = color;
        this.peso = 0;
        this.predecesor = null;
        this.visitado = false;
        this.marcado = false;
    }

    public void pintaVertice(Graphics2D g) {
        g.setColor(getColor());
        g.fillOval(getX() - getD() / 2, getY() - getD() / 2, getD(), getD());
        g.setColor(Color.BLACK);
        g.drawString(getNombreV(), getX() - getD() / 2, getY() - getD() / 2);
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

    public int getPeso() {
        return peso;
    }

    public void setPeso(int peso) {
        this.peso = peso;
    }

    public String getPredecesor() {
        return predecesor;
    }

    public void setPredecesor(String predecesor) {
        this.predecesor = predecesor;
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
