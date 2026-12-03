package proyecto_3_corte;

import java.awt.Color;
import java.util.ArrayList;

public final class RedesEjemplo {

    private RedesEjemplo() {
    }

    public static void cargaAnillo(ArrayList<Vertice> vertices, ArrayList<Arista> aristas,
            Color colorVertice, Color colorArista) {
        int[][] posiciones = {
            {125, 55}, {295, 55}, {365, 155},
            {295, 255}, {125, 255}, {55, 155}
        };
        int[][] enlaces = {
            {0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 0}
        };
        String[] tipos = {
            "Router", "Router", "Switch", "Servidor", "Switch", "Servidor"
        };
        cargaRed(vertices, aristas, colorVertice, colorArista, posiciones, enlaces, tipos);
    }

    public static void cargaTroncal(ArrayList<Vertice> vertices, ArrayList<Arista> aristas,
            Color colorVertice, Color colorArista) {
        int[][] posiciones = {
            {45, 85}, {130, 155}, {45, 225},
            {210, 155}, {290, 155}, {375, 85}, {375, 225}
        };
        int[][] enlaces = {
            {0, 1}, {1, 2}, {2, 0},
            {1, 3}, {3, 4},
            {4, 5}, {5, 6}, {6, 4}
        };
        String[] tipos = {
            "Router", "Switch", "Switch", "Router", "Router", "Servidor", "Servidor"
        };
        cargaRed(vertices, aristas, colorVertice, colorArista, posiciones, enlaces, tipos);
    }

    public static void cargaDisconexa(ArrayList<Vertice> vertices, ArrayList<Arista> aristas,
            Color colorVertice, Color colorArista) {
        int[][] posiciones = {
            {95, 55}, {45, 145}, {145, 145},
            {275, 65}, {365, 65}, {365, 155},
            {265, 250}, {355, 250}
        };
        int[][] enlaces = {
            {0, 1}, {1, 2}, {2, 0},
            {3, 4}, {4, 5},
            {6, 7}
        };
        String[] tipos = {
            "Router", "Switch", "Servidor",
            "Router", "Switch", "Servidor",
            "Switch", "Servidor"
        };
        cargaRed(vertices, aristas, colorVertice, colorArista, posiciones, enlaces, tipos);
    }

    private static void cargaRed(ArrayList<Vertice> vertices, ArrayList<Arista> aristas,
            Color colorVertice, Color colorArista, int[][] posiciones, int[][] enlaces,
            String[] tipos) {
        aristas.clear();
        vertices.clear();

        for (int i = 0; i < posiciones.length; i++) {
            vertices.add(new Vertice(posiciones[i][0], posiciones[i][1], i,
                    colorVertice, tipos[i]));
        }

        for (int[] enlace : enlaces) {
            Vertice origen = vertices.get(enlace[0]);
            Vertice destino = vertices.get(enlace[1]);
            aristas.add(new Arista(origen, destino, colorArista));
        }
    }
}