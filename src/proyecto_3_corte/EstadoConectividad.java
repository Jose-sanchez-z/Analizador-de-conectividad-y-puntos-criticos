/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyecto_3_corte;

import java.util.ArrayList;
import java.util.StringJoiner;

public final class EstadoConectividad {
    private final String descripcion;

    public EstadoConectividad(boolean conexa, int cantidadV, int cantidadA,
            ArrayList<ArrayList<Vertice>> componentes,
            ArrayList<Vertice> puntosCorte, ArrayList<Arista> puentes) {
        descripcion = "Estado general: " + (conexa ? "Conexa" : "Disconexa")
                + "\n|V| = " + cantidadV + "    |A| = " + cantidadA
                + "\n" + muestraComponentes(componentes)
                + "\nPuntos de corte (" + puntosCorte.size() + "): "
                + nombresVertices(puntosCorte)
                + "\nPuentes (" + puentes.size() + "): " + nombresAristas(puentes);
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static String muestraComponentes(ArrayList<ArrayList<Vertice>> componentes) {
        StringBuilder texto = new StringBuilder("Componentes conexos: ")
                .append(componentes.size());
        for (int i = 0; i < componentes.size(); i++) {
            texto.append("\n  ").append(i + 1).append(". { ")
                    .append(nombresVertices(componentes.get(i))).append(" }");
        }
        return texto.toString();
    }

    public static String nombresVertices(ArrayList<Vertice> vertices) {
        StringJoiner nombres = new StringJoiner(", ");
        for (Vertice v : vertices) {
            nombres.add(v.getNombreV());
        }
        return vertices.isEmpty() ? "ninguno" : nombres.toString();
    }

    public static String nombresAristas(ArrayList<Arista> aristas) {
        StringJoiner nombres = new StringJoiner(", ");
        for (Arista a : aristas) {
            nombres.add(a.getNombreA());
        }
        return aristas.isEmpty() ? "ninguno" : nombres.toString();
    }

    public static String comparaFallo(String elemento,
            EstadoConectividad antes, EstadoConectividad despues) {
        return "Elemento retirado: " + elemento
                + "\n\nANTES DEL FALLO\n" + antes.getDescripcion()
                + "\n\nDESPUÉS DEL FALLO\n" + despues.getDescripcion();
    }
}