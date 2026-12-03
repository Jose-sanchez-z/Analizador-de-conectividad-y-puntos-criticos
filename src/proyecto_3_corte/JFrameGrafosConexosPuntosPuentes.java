package proyecto_3_corte;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.StringJoiner;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class JFrameGrafosConexosPuntosPuentes extends javax.swing.JFrame {

    private static final Color CV1 = new Color(0, 196, 255);
    private static final Color CV2 = new Color(42, 157, 143);
    private static final Color CA1 = new Color(150, 150, 150);
    private static final Color CA2 = new Color(103, 240, 48);
    private static final Color COLOR_CONTINGENCIA = new Color(46, 204, 113);
    private static final String[] TIPOS_DISPOSITIVO = {"Router", "Switch", "Servidor"};
    private static final String METODO_CONTINGENCIA = "Algoritmo: Detección por BFS + Reconexión voraz mínima (MST entre componentes)";

    private final ArrayList<Vertice> vertices = new ArrayList<>();
    private final ArrayList<Arista> aristas = new ArrayList<>();
    private final PintaGrafo panelGrafo = new PintaGrafo(vertices, aristas);

    private int[][] matrizAd;
    private int[][] matrizIn;
    private String definicionG;
    private Vertice verticeSelec1;

    private Vertice verticeEnArrastre;
    private int desplazamientoX;
    private int desplazamientoY;
    private boolean huboArrastre;

    private void inicializaAnalizador() {
        jP_grafo.setLayout(new BorderLayout());
        jP_grafo.add(panelGrafo, BorderLayout.CENTER);

        MouseAdapter editorGrafo = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evt) {
                huboArrastre = false;
                verticeEnArrastre = null;

                if (SwingUtilities.isLeftMouseButton(evt)) {
                    verticeEnArrastre = buscaVertice(vertices, evt.getX(), evt.getY());
                    if (verticeEnArrastre != null) {
                        desplazamientoX = evt.getX() - verticeEnArrastre.getX();
                        desplazamientoY = evt.getY() - verticeEnArrastre.getY();
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent evt) {
                if (verticeEnArrastre == null) {
                    return;
                }

                huboArrastre = true;
                verticeSelec1 = null;

                int radio = Vertice.getD() / 2;
                int x = Math.max(radio,
                        Math.min(panelGrafo.getWidth() - radio, evt.getX() - desplazamientoX));
                int y = Math.max(radio,
                        Math.min(panelGrafo.getHeight() - radio, evt.getY() - desplazamientoY));

                verticeEnArrastre.setX(x);
                verticeEnArrastre.setY(y);
                panelGrafo.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent evt) {
                if (SwingUtilities.isLeftMouseButton(evt)) {
                    verticeEnArrastre = null;
                }
            }

            @Override
            public void mouseClicked(MouseEvent evt) {
                if (!huboArrastre) {
                    jP_grafoMouseClicked(evt);
                }
            }
        };

        panelGrafo.addMouseListener(editorGrafo);
        panelGrafo.addMouseMotionListener(editorGrafo);

        JTextArea[] areas = {
            jTA_definicion, jTA_adyacencia, jTA_incidencia,
            jTA_listasAdyacencia, jTA_resultados
        };

        for (JTextArea area : areas) {
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        }

        actualizaInformacionGrafo();
    }

    
    public JFrameGrafosConexosPuntosPuentes() {
        initComponents();
        inicializaAnalizador();
    }

    private int buscaIndiceVertice(ArrayList<Vertice> v, String nomV) {
        for (int i = 0; i < v.size(); i++) {
            if (v.get(i).getNombreV().equals(nomV)) {
                return i;
            }
        }
        return -1;
    }

    private int buscaIndiceArista(ArrayList<Arista> a, String nomV1, String nomV2) {
        for (int i = 0; i < a.size(); i++) {
            Arista arista = a.get(i);
            if (arista != null) {
                String v1 = arista.getV1().getNombreV();
                String v2 = arista.getV2().getNombreV();
                if ((v1.equals(nomV1) && v2.equals(nomV2))
                        || (v1.equals(nomV2) && v2.equals(nomV1))) {
                    return i;
                }
            }
        }
        return -1;
    }

    private Vertice buscaVertice(ArrayList<Vertice> v, int x, int y) {
        int radio = Vertice.getD() / 2;
        for (Vertice vertice : v) {
            int dx = x - vertice.getX();
            int dy = y - vertice.getY();
            if (dx * dx + dy * dy <= radio * radio) {
                return vertice;
            }
        }
        return null;
    }

    private int[][] generaAdyacencia(ArrayList<Vertice> v, ArrayList<Arista> a) {
        int[][] m = new int[v.size()][v.size()];
        for (int i = 0; i < a.size(); i++) {
            int x = buscaIndiceVertice(v, a.get(i).getV1().getNombreV());
            int y = buscaIndiceVertice(v, a.get(i).getV2().getNombreV());
            m[x][y] = 1;
            m[y][x] = 1;
        }
        return m;
    }

    private int[][] generaIncidencia(ArrayList<Vertice> v, ArrayList<Arista> a) {
        int[][] m = new int[v.size()][a.size()];
        for (int i = 0; i < a.size(); i++) {
            int x = buscaIndiceVertice(v, a.get(i).getV1().getNombreV());
            int y = buscaIndiceVertice(v, a.get(i).getV2().getNombreV());
            m[x][i] = 1;
            m[y][i] = 1;
        }
        return m;
    }

    private String muestraAdyacencia(int[][] m, ArrayList<Vertice> v) {
        StringBuilder cadena = new StringBuilder();
        for (Vertice vertice : v) {
            cadena.append("\t").append(vertice.getNombreV());
        }
        cadena.append("\n");
        for (int i = 0; i < v.size(); i++) {
            cadena.append(v.get(i).getNombreV()).append("\t");
            for (int j = 0; j < v.size(); j++) {
                cadena.append(m[i][j]).append("\t");
            }
            cadena.append("\n");
        }
        return cadena.toString();
    }

    private String muestraIncidencia(int[][] m, ArrayList<Arista> a,
            ArrayList<Vertice> v) {
        StringBuilder cadena = new StringBuilder();
        for (Arista arista : a) {
            cadena.append("\t").append(arista.getNombreA());
        }
        cadena.append("\n");
        for (int i = 0; i < v.size(); i++) {
            cadena.append(v.get(i).getNombreV()).append("\t");
            for (int j = 0; j < a.size(); j++) {
                cadena.append(m[i][j]).append("\t");
            }
            cadena.append("\n");
        }
        return cadena.toString();
    }

    private String muestraDefinicion(ArrayList<Vertice> v, ArrayList<Arista> a) {
        StringBuilder cadena = new StringBuilder("V = { ");
        for (int i = 0; i < v.size(); i++) {
            if (i > 0) {
                cadena.append(", ");
            }
            cadena.append(v.get(i).getNombreV());
        }
        cadena.append(" }\nA = { ");
        for (int i = 0; i < a.size(); i++) {
            if (i > 0) {
                cadena.append(", ");
            }
            cadena.append(a.get(i).getNombreA());
        }
        return cadena.append(" }").toString();
    }

    private String muestraListasAdyacencia(int[][] m, ArrayList<Vertice> v) {
        StringBuilder cadena = new StringBuilder();
        for (int i = 0; i < v.size(); i++) {
            StringJoiner vecinos = new StringJoiner(", ", "[", "]");
            for (int j = 0; j < v.size(); j++) {
                if (m[i][j] != 0) {
                    vecinos.add(v.get(j).getNombreV());
                }
            }
            cadena.append(v.get(i).getNombreV()).append(" -> ")
                    .append(vecinos).append("\n");
        }
        return cadena.toString();
    }

    private void actualizaInformacionGrafo() {
        matrizAd = generaAdyacencia(vertices, aristas);
        matrizIn = generaIncidencia(vertices, aristas);
        definicionG = muestraDefinicion(vertices, aristas);
        jTA_definicion.setText(definicionG);
        jTA_adyacencia.setText(muestraAdyacencia(matrizAd, vertices));
        jTA_incidencia.setText(muestraIncidencia(matrizIn, aristas, vertices));
        jTA_listasAdyacencia.setText(muestraListasAdyacencia(matrizAd, vertices));
        panelGrafo.repaint();
    }

    private void reiniciaRecorrido(ArrayList<Vertice> v) {
        for (Vertice vertice : v) {
            vertice.setVisitado(false);
            vertice.setMarcado(false);
        }
    }

    private void reiniciaGrafo() {
        reiniciaRecorrido(vertices);
        for (Vertice v : vertices) {
            v.setColor(CV1);
           
        }
        for (Arista a : aristas) {
            if (!a.isContingencia()) {
                a.setColor(CA1);
            }
        }
        panelGrafo.repaint();
    }

    private ArrayList<Vertice> recorreComponente(ArrayList<Vertice> v, ArrayList<Arista> a, int origen) {
        Queue<Integer> cola = new LinkedList<>();
        ArrayList<Vertice> componente = new ArrayList<>();
        v.get(origen).setMarcado(true);
        cola.add(origen);

        while (!cola.isEmpty()) {
            Vertice actual = v.get(cola.poll());
            actual.setVisitado(true);
            componente.add(actual);

            for (int i = 0; i < v.size(); i++) {
                Vertice vecino = v.get(i);
                if (!vecino.isMarcado()
                        && buscaIndiceArista(a, actual.getNombreV(), vecino.getNombreV()) != -1) {
                    vecino.setMarcado(true);
                    cola.add(i);
                }
            }
        }
        return componente;
    }

    private boolean esConexo(ArrayList<Vertice> v, ArrayList<Arista> a) {
        if (v.isEmpty()) {
            return false;
        }
        reiniciaRecorrido(v);
        boolean conexo = recorreComponente(v, a, 0).size() == v.size();
        reiniciaRecorrido(v);
        return conexo;
    }

    private ArrayList<ArrayList<Vertice>> hallaComponentesConexos(ArrayList<Vertice> v, ArrayList<Arista> a) {
        ArrayList<ArrayList<Vertice>> componentes = new ArrayList<>();
        reiniciaRecorrido(v);
        for (int i = 0; i < v.size(); i++) {
            if (!v.get(i).isVisitado()) {
                componentes.add(recorreComponente(v, a, i));
            }
        }
        reiniciaRecorrido(v);
        return componentes;
    }

    private void retiraAristasIncidentes(ArrayList<Arista> a, Vertice punto) {
        for (int i = a.size() - 1; i >= 0; i--) {
            Arista arista = a.get(i);
            boolean esV1 = arista.getV1().getNombreV().equals(punto.getNombreV());
            boolean esV2 = arista.getV2().getNombreV().equals(punto.getNombreV());
            if (esV1 || esV2) {
                a.remove(i);
            }
        }
    }

    private ArrayList<Vertice> hallaPuntos(ArrayList<Vertice> v, ArrayList<Arista> a) {
        ArrayList<Vertice> puntosCorte = new ArrayList<>();
        if (v == null || a == null || v.size() < 3) {
            return puntosCorte;
        }

        int cantidadInicial = hallaComponentesConexos(v, a).size();
        for (int i = 0; i < v.size(); i++) {
            Vertice punto = v.get(i);
            ArrayList<Vertice> tempV = new ArrayList<>(v);
            ArrayList<Arista> tempA = new ArrayList<>(a);
            retiraAristasIncidentes(tempA, punto);
            tempV.remove(i);

            if (hallaComponentesConexos(tempV, tempA).size() > cantidadInicial) {
                puntosCorte.add(punto);
            }
        }
        return puntosCorte;
    }

    private ArrayList<Arista> hallaPuentes(ArrayList<Vertice> v, ArrayList<Arista> a) {
        ArrayList<Arista> puentes = new ArrayList<>();
        if (v == null || a == null || v.size() < 2) {
            return puentes;
        }

        int cantidadInicial = hallaComponentesConexos(v, a).size();
        for (int i = 0; i < a.size(); i++) {
            Arista puente = a.get(i);
            ArrayList<Arista> tempA = new ArrayList<>(a);
            tempA.remove(i);

            if (hallaComponentesConexos(v, tempA).size() > cantidadInicial) {
                puentes.add(puente);
            }
        }
        return puentes;
    }

    private EstadoConectividad capturaEstado(boolean resaltar) {
        boolean conexa = esConexo(vertices, aristas);
        ArrayList<ArrayList<Vertice>> componentes
                = hallaComponentesConexos(vertices, aristas);
        ArrayList<Vertice> auxV = hallaPuntos(vertices, aristas);
        ArrayList<Arista> auxA = hallaPuentes(vertices, aristas);

        if (resaltar) {
            resaltaPuntos(auxV);
            resaltaPuentes(auxA);
        }

        return new EstadoConectividad(conexa, vertices.size(), aristas.size(),
                componentes, auxV, auxA);
    }

    private void resaltaPuntos(ArrayList<Vertice> auxV) {
        for (Vertice v : auxV) {
            v.setColor(CV2);
        }
    }

    private void resaltaPuentes(ArrayList<Arista> auxA) {
        for (Arista a : auxA) {
            a.setColor(CA2);
        }
    }

    private void muestraResultado(String texto) {
        jTA_resultados.setText(texto);
        jTA_resultados.setCaretPosition(0);
        panelGrafo.repaint();
    }

    private void finalizaFallo(String elemento, EstadoConectividad antes) {
        reiniciaGrafo();
        actualizaInformacionGrafo();
        EstadoConectividad despues = capturaEstado(true);
        muestraResultado(EstadoConectividad.comparaFallo(elemento, antes, despues));
    }

    private boolean confirmaRetiro(String elemento) {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Deseas retirar " + elemento + " y comparar ambos estados?",
                "Simular fallo", JOptionPane.YES_NO_OPTION);
        return opcion == JOptionPane.YES_OPTION;
    }

    private void eliminaVertice(Vertice v) {
        String elemento = "el vértice " + v.getNombreV();
        if (confirmaRetiro(elemento)) {
            EstadoConectividad antes = capturaEstado(false);
            retiraAristasIncidentes(aristas, v);
            vertices.remove(v);
            finalizaFallo("Vértice " + v.getNombreV(), antes);
        }
    }

    private void eliminaArista(int indice) {
        Arista arista = aristas.get(indice);
        if (confirmaRetiro("la arista " + arista.getNombreA())) {
            EstadoConectividad antes = capturaEstado(false);
            aristas.remove(indice);
            finalizaFallo("Arista " + arista.getNombreA(), antes);
        }
    }

    private void actualizaTrasAgregar() {
        reiniciaGrafo();
        actualizaInformacionGrafo();
        muestraResultado("");
    }

    private void agregaVertice(int x, int y) {
        for (int i = 0; i < 26; i++) {
            String nombre = Character.toString((char) ('A' + i));
            if (buscaIndiceVertice(vertices, nombre) == -1) {
                String tipo = eligeTipoDispositivo();
                if (tipo == null) {
                    return;
                }
                vertices.add(new Vertice(x, y, i, CV1, tipo));
                actualizaTrasAgregar();
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Se alcanzó el límite de 26 vértices (A–Z).");
    }

    private String eligeTipoDispositivo() {
        int seleccion = JOptionPane.showOptionDialog(
                this,
                "Selecciona el tipo de dispositivo para el nuevo vértice.",
                "Nuevo dispositivo",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                TIPOS_DISPOSITIVO,
                TIPOS_DISPOSITIVO[0]);

        return seleccion < 0 ? null : TIPOS_DISPOSITIVO[seleccion];
    }

    private String calculaIndicadores(boolean conexa, int cantidadV, int cantidadA,
            int cantidadPuntos, int cantidadPuentes) {
        double gradoPromedio = cantidadV == 0 ? 0.0 : 2.0 * cantidadA / cantidadV;
        double porcentajePuntos = cantidadV == 0 ? 0.0 : 100.0 * cantidadPuntos / cantidadV;
        double porcentajePuentes = cantidadA == 0 ? 0.0 : 100.0 * cantidadPuentes / cantidadA;
        String vulnerabilidad = clasificaVulnerabilidad(
                conexa, cantidadV, porcentajePuntos, porcentajePuentes);

        return String.format(java.util.Locale.forLanguageTag("es-CO"),
                "%n%nINDICADORES DE CONECTIVIDAD%n"
                + "Grado promedio: %.2f%n"
                + "Puntos de corte respecto a los vértices: %.2f %%%n"
                + "Puentes respecto a las aristas: %.2f %%%n"
                + "Vulnerabilidad: %s",
                gradoPromedio, porcentajePuntos, porcentajePuentes, vulnerabilidad);
    }

    private String clasificaVulnerabilidad(boolean conexa, int cantidadV,
            double porcentajePuntos, double porcentajePuentes) {
        if (cantidadV == 0) {
            return "Baja (grafo vacío)";
        }

        double mayorPorcentajeCritico = Math.max(porcentajePuntos, porcentajePuentes);

        if (!conexa || mayorPorcentajeCritico >= 30.0) {
            return "Alta";
        }
        if (mayorPorcentajeCritico >= 10.0) {
            return "Media";
        }
        return "Baja";
    }

    private void jP_grafoMouseClicked(MouseEvent evt) {
        if (evt.getClickCount() != 1) {
            return;
        }

        Vertice v = buscaVertice(vertices, evt.getX(), evt.getY());

        if (SwingUtilities.isLeftMouseButton(evt)) {
            verticeSelec1 = null;
            if (v == null) {
                agregaVertice(evt.getX(), evt.getY());
            } else {
                eliminaVertice(v);
            }
            return;
        }

        if (!SwingUtilities.isRightMouseButton(evt)) {
            return;
        }
        if (v == null || v == verticeSelec1) {
            verticeSelec1 = null;
            return;
        }
        if (verticeSelec1 == null) {
            verticeSelec1 = v;
            return;
        }

        Vertice origen = verticeSelec1;
        verticeSelec1 = null;
        int indice = buscaIndiceArista(aristas, origen.getNombreV(), v.getNombreV());
        if (indice == -1) {
            aristas.add(new Arista(origen, v, CA1));
            actualizaTrasAgregar();
        } else {
            eliminaArista(indice);
        }
    }

//    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jP_algoritmos = new javax.swing.JPanel();
        jB_conexo = new javax.swing.JButton();
        jB_puntos = new javax.swing.JButton();
        jB_puentes = new javax.swing.JButton();
        jB_diagnostico = new javax.swing.JButton();
        jB_cargarEjemplo = new javax.swing.JButton();
        jB_simularFallo = new javax.swing.JButton();
        jB_contingencia = new javax.swing.JButton();
        jP_grafoBase = new javax.swing.JPanel();
        jP_grafo = new javax.swing.JPanel();
        jB_reiniciaG = new javax.swing.JButton();
        panel_1 = new javax.swing.JScrollPane();
        jTA_resultados = new javax.swing.JTextArea();
        jP_instrucciones = new javax.swing.JPanel();
        jL_vertices = new javax.swing.JLabel();
        jL_aristas = new javax.swing.JLabel();
        jL_eliminaV = new javax.swing.JLabel();
        jL_eliminaA = new javax.swing.JLabel();
        jL_mover = new javax.swing.JLabel();
        jSP_adyacencia = new javax.swing.JScrollPane();
        jTA_adyacencia = new javax.swing.JTextArea();
        jSP_incidencia = new javax.swing.JScrollPane();
        jTA_incidencia = new javax.swing.JTextArea();
        jSP_listasAdyacencia = new javax.swing.JScrollPane();
        jTA_listasAdyacencia = new javax.swing.JTextArea();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTA_definicion = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Analizador de Conectividad, Puntos Críticos y Contingencia.");

        jP_algoritmos.setBorder(javax.swing.BorderFactory.createTitledBorder("Algoritmos"));

        jB_conexo.setText("Conexo");
        jB_conexo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_conexoActionPerformed(evt);
            }
        });

        jB_puntos.setText("Puntos de corte");
        jB_puntos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_puntosActionPerformed(evt);
            }
        });

        jB_puentes.setText("Puentes");
        jB_puentes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_puentesActionPerformed(evt);
            }
        });

        jB_diagnostico.setText("Diagnostico completo");
        jB_diagnostico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_diagnosticoActionPerformed(evt);
            }
        });

        jB_cargarEjemplo.setText("Cargar ejemplo");
        jB_cargarEjemplo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_cargarEjemploActionPerformed(evt);
            }
        });

        jB_simularFallo.setText("Simular fallo");
        jB_simularFallo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_simularFalloActionPerformed(evt);
            }
        });

        jB_contingencia.setText("Contingencia");
        jB_contingencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_contingenciaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jP_algoritmosLayout = new javax.swing.GroupLayout(jP_algoritmos);
        jP_algoritmos.setLayout(jP_algoritmosLayout);
        jP_algoritmosLayout.setHorizontalGroup(
            jP_algoritmosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jP_algoritmosLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jP_algoritmosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jB_contingencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jB_simularFallo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jB_conexo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jB_puntos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jB_puentes, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jB_diagnostico, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jB_cargarEjemplo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jP_algoritmosLayout.setVerticalGroup(
            jP_algoritmosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jP_algoritmosLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jB_conexo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jB_puntos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jB_puentes)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jB_diagnostico)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jB_cargarEjemplo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jB_simularFallo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jB_contingencia)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        jP_grafoBase.setBorder(javax.swing.BorderFactory.createTitledBorder("Topología de Red de Comunicaciones"));
        jP_grafoBase.setMinimumSize(new java.awt.Dimension(450, 338));

        jP_grafo.setInheritsPopupMenu(true);
        jP_grafo.setPreferredSize(new java.awt.Dimension(420, 338));
        jP_grafo.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                jP_grafoMouseDragged(evt);
            }
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                jP_grafoMouseMoved(evt);
            }
        });
        jP_grafo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jP_grafoMousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                jP_grafoMouseReleased(evt);
            }
        });

        javax.swing.GroupLayout jP_grafoLayout = new javax.swing.GroupLayout(jP_grafo);
        jP_grafo.setLayout(jP_grafoLayout);
        jP_grafoLayout.setHorizontalGroup(
            jP_grafoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jP_grafoLayout.setVerticalGroup(
            jP_grafoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 338, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jP_grafoBaseLayout = new javax.swing.GroupLayout(jP_grafoBase);
        jP_grafoBase.setLayout(jP_grafoBaseLayout);
        jP_grafoBaseLayout.setHorizontalGroup(
            jP_grafoBaseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jP_grafoBaseLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jP_grafo, javax.swing.GroupLayout.DEFAULT_SIZE, 428, Short.MAX_VALUE)
                .addContainerGap())
        );
        jP_grafoBaseLayout.setVerticalGroup(
            jP_grafoBaseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jP_grafoBaseLayout.createSequentialGroup()
                .addComponent(jP_grafo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jB_reiniciaG.setText("Reiniciar Grafo");
        jB_reiniciaG.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jB_reiniciaGActionPerformed(evt);
            }
        });

        panel_1.setBorder(javax.swing.BorderFactory.createTitledBorder("Resultados"));

        jTA_resultados.setColumns(20);
        jTA_resultados.setRows(5);
        panel_1.setViewportView(jTA_resultados);

        jP_instrucciones.setBorder(javax.swing.BorderFactory.createTitledBorder("Instrucciones"));

        jL_vertices.setText("CREAR VÉRTICES:  Haga clic izquierdo sobre el panel \"Grafo\"");

        jL_aristas.setText("CREAR ARISTAS: Haga clic derecho sobre el par de vértices a relacionar y agregue el peso ");

        jL_eliminaV.setText("ELIMINAR ARISTAS: Haga clic derecho sobre un par de vértices de una arista existente");

        jL_eliminaA.setText("ELIMINAR ARISTAS: Haga clic derecho sobre un par de vértices de una arista existente");

        jL_mover.setText("MOVER: Haga clic izquierdo sostenido sobre un vértice y arrastre");

        javax.swing.GroupLayout jP_instruccionesLayout = new javax.swing.GroupLayout(jP_instrucciones);
        jP_instrucciones.setLayout(jP_instruccionesLayout);
        jP_instruccionesLayout.setHorizontalGroup(
            jP_instruccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jP_instruccionesLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jP_instruccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jL_eliminaA, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 609, Short.MAX_VALUE)
                    .addComponent(jL_vertices, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jL_aristas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jL_mover, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jP_instruccionesLayout.createSequentialGroup()
                        .addComponent(jL_eliminaV, javax.swing.GroupLayout.PREFERRED_SIZE, 503, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jP_instruccionesLayout.setVerticalGroup(
            jP_instruccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jP_instruccionesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jL_vertices)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jL_aristas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jL_eliminaV)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jL_eliminaA)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jL_mover)
                .addContainerGap(7, Short.MAX_VALUE))
        );

        jSP_adyacencia.setBorder(javax.swing.BorderFactory.createTitledBorder("Matriz de Adyacencia"));

        jTA_adyacencia.setColumns(20);
        jTA_adyacencia.setRows(5);
        jSP_adyacencia.setViewportView(jTA_adyacencia);

        jSP_incidencia.setBorder(javax.swing.BorderFactory.createTitledBorder("Matriz de Incidencia"));

        jTA_incidencia.setColumns(20);
        jTA_incidencia.setRows(5);
        jSP_incidencia.setViewportView(jTA_incidencia);

        jSP_listasAdyacencia.setBorder(javax.swing.BorderFactory.createTitledBorder("Listas de Adyacencia"));

        jTA_listasAdyacencia.setColumns(20);
        jTA_listasAdyacencia.setRows(5);
        jSP_listasAdyacencia.setViewportView(jTA_listasAdyacencia);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createTitledBorder("Definciones"));

        jTA_definicion.setColumns(20);
        jTA_definicion.setRows(5);
        jScrollPane1.setViewportView(jTA_definicion);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jP_instrucciones, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jP_algoritmos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jB_reiniciaG, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jP_grafoBase, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(panel_1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jSP_listasAdyacencia, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSP_incidencia, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSP_adyacencia, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane1))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 7, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jSP_adyacencia, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSP_incidencia, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSP_listasAdyacencia, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jP_algoritmos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jB_reiniciaG, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jP_grafoBase, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panel_1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jP_instrucciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jP_grafoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jP_grafoMousePressed

    }//GEN-LAST:event_jP_grafoMousePressed

    // El método recibe como parámetro un objeto de tipo MouseEvent, denominado evt, que contiene información sobre el evento de liberación del botón del mouse ocurrido sobre el componente gráfico jP_grafo
    private void jP_grafoMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jP_grafoMouseReleased

    }//GEN-LAST:event_jP_grafoMouseReleased

   private void cancelaSeleccion() {
        verticeSelec1 = null;

    }

    private void jB_reiniciaGActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_reiniciaGActionPerformed
        cancelaSeleccion();
        aristas.clear();
        vertices.clear();
        actualizaInformacionGrafo();
        muestraResultado("");
    }//GEN-LAST:event_jB_reiniciaGActionPerformed

    // Detecta el vértice ubicado bajo el cursor del mouse y cambia su color para resaltarlo, restaurando el color del vértice anterior cuando corresponda.
    private void jP_grafoMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jP_grafoMouseMoved

    }//GEN-LAST:event_jP_grafoMouseMoved

    // Permite arrastrar un vértice por el panel del grafo, limitando su posición a los límites del área de dibujo y actualizando su representación gráfica.
    private void jP_grafoMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jP_grafoMouseDragged

    }//GEN-LAST:event_jP_grafoMouseDragged

    private void jB_puentesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_puentesActionPerformed
        reiniciaGrafo();
        ArrayList<Arista> auxA = hallaPuentes(vertices, aristas);
        resaltaPuentes(auxA);
        muestraResultado("Puentes (" + auxA.size() + "): "
                + EstadoConectividad.nombresAristas(auxA));
    }//GEN-LAST:event_jB_puentesActionPerformed

    private void jB_conexoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_conexoActionPerformed
        reiniciaGrafo();

        boolean conexa = esConexo(vertices, aristas);
        ArrayList<ArrayList<Vertice>> componentes = hallaComponentesConexos(vertices, aristas);

        if (componentes.size() > 1) {
            coloreaComponentes(componentes);
        }

        muestraResultado("Estado general: " + (conexa ? "Conexa" : "Disconexa")
                + "\n" + EstadoConectividad.muestraComponentes(componentes));
    }//GEN-LAST:event_jB_conexoActionPerformed

    private void jB_puntosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_puntosActionPerformed
        reiniciaGrafo();
        ArrayList<Vertice> auxV = hallaPuntos(vertices, aristas);
        resaltaPuntos(auxV);
        muestraResultado("Puntos de corte (" + auxV.size() + "): "
                + EstadoConectividad.nombresVertices(auxV));
    }//GEN-LAST:event_jB_puntosActionPerformed
    private void coloreaComponentes(ArrayList<ArrayList<Vertice>> componentes) {
        for (int i = 0; i < componentes.size(); i++) {
            float tono = (i * 0.618034f + 0.08f) % 1.0f;
            Color colorComponente = Color.getHSBColor(tono, 0.42f, 0.98f);

            for (Vertice v : componentes.get(i)) {
                v.setColor(colorComponente);
            }
        }
    }
    private void jB_diagnosticoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_diagnosticoActionPerformed

        reiniciaGrafo();

        boolean conexa = esConexo(vertices, aristas);
        ArrayList<ArrayList<Vertice>> componentes = hallaComponentesConexos(vertices, aristas);
        ArrayList<Vertice> puntosCorte = hallaPuntos(vertices, aristas);
        ArrayList<Arista> puentes = hallaPuentes(vertices, aristas);

        resaltaPuntos(puntosCorte);
        resaltaPuentes(puentes);

        EstadoConectividad estado = new EstadoConectividad(
                conexa, vertices.size(), aristas.size(), componentes, puntosCorte, puentes);
        String indicadores = calculaIndicadores(
                conexa, vertices.size(), aristas.size(), puntosCorte.size(), puentes.size());

        muestraResultado("DIAGNÓSTICO COMPLETO\n\n" + estado.getDescripcion() + indicadores);

    }//GEN-LAST:event_jB_diagnosticoActionPerformed

    private void jB_cargarEjemploActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_cargarEjemploActionPerformed
        String[] opciones = {
            "Red en anillo redundante",
            "Red troncal con cuello de botella",
            "Red disconexa en tres componentes"
        };

        Object seleccion = JOptionPane.showInputDialog(
                this,
                "Selecciona la topología que quieres cargar.",
                "Cargar ejemplo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (seleccion == null) {
            return;
        }

        if (!vertices.isEmpty()) {
            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Quieres reemplazar el grafo actual por este ejemplo?",
                    "Cargar ejemplo",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        verticeSelec1 = null;

        if (opciones[0].equals(seleccion)) {
            RedesEjemplo.cargaAnillo(vertices, aristas, CV1, CA1);
        } else if (opciones[1].equals(seleccion)) {
            RedesEjemplo.cargaTroncal(vertices, aristas, CV1, CA1);
        } else {
            RedesEjemplo.cargaDisconexa(vertices, aristas, CV1, CA1);
        }

        actualizaInformacionGrafo();
        jB_conexoActionPerformed(evt);
    }//GEN-LAST:event_jB_cargarEjemploActionPerformed
    private EstadoConectividad calculaEstadoSimulacion(
            ArrayList<Vertice> v, ArrayList<Arista> a) {
        boolean conexa = esConexo(v, a);
        ArrayList<ArrayList<Vertice>> componentes = hallaComponentesConexos(v, a);
        ArrayList<Vertice> puntosCorte = hallaPuntos(v, a);
        ArrayList<Arista> puentes = hallaPuentes(v, a);

        return new EstadoConectividad(
                conexa, v.size(), a.size(), componentes, puntosCorte, puentes);
    }
    private void jB_simularFalloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_simularFalloActionPerformed
        String entrada = JOptionPane.showInputDialog(
                this,
                "Escribe el nombre de un vértice (C) o de una arista (CD).",
                "Simular fallo",
                JOptionPane.QUESTION_MESSAGE);

        if (entrada == null) {
            return;
        }

        String nombre = entrada.trim().toUpperCase(java.util.Locale.ROOT);
        int indiceVertice = -1;
        int indiceArista = -1;

        if (nombre.matches("[A-Z]")) {
            indiceVertice = buscaIndiceVertice(vertices, nombre);
        } else if (nombre.matches("[A-Z]{2}")) {
            indiceArista = buscaIndiceArista(
                    aristas, nombre.substring(0, 1), nombre.substring(1, 2));
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Escribe una letra para un vértice o dos letras para una arista.",
                    "Nombre inválido",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (indiceVertice == -1 && indiceArista == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "El elemento «" + nombre + "» no existe en el grafo actual.",
                    "Elemento no encontrado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        EstadoConectividad antes = calculaEstadoSimulacion(vertices, aristas);
        ArrayList<Vertice> tempV = new ArrayList<>(vertices);
        ArrayList<Arista> tempA = new ArrayList<>(aristas);

        if (indiceVertice >= 0) {
            Vertice vertice = tempV.remove(indiceVertice);
            tempA.removeIf(a -> a.getV1() == vertice || a.getV2() == vertice);
        } else {
            tempA.remove(indiceArista);
        }

        EstadoConectividad despues = calculaEstadoSimulacion(tempV, tempA);

        reiniciaGrafo();
        Color rojoFallo = new Color(231, 76, 60);
        String elemento;

        if (indiceVertice >= 0) {
            Vertice vertice = vertices.get(indiceVertice);
            vertice.setColor(rojoFallo);
            elemento = "Vértice " + vertice.getNombreV();
        } else {
            Arista arista = aristas.get(indiceArista);
            arista.setColor(rojoFallo);
            elemento = "Arista " + arista.getNombreA();
        }

        muestraResultado("SIMULACIÓN NO DESTRUCTIVA\n\n"
                + EstadoConectividad.comparaFallo(elemento, antes, despues));
    }//GEN-LAST:event_jB_simularFalloActionPerformed

    private void jB_contingenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jB_contingenciaActionPerformed
       calcularContingencia();
    }//GEN-LAST:event_jB_contingenciaActionPerformed

    

    private void calcularContingencia() {
        reiniciaGrafo();
        ArrayList<ArrayList<Vertice>> componentes = hallaComponentesConexos(vertices, aristas);

        if (vertices.size() < 2) {
            muestraResultado(encabezadoContingencia()
                    + "\nEstado previo: " + vertices.size() + " vértice(s)."
                    + "\nLa red ya se encuentra conexa (1 componente) "
                    + "y no requiere enlaces de contingencia.");
            return;
        }

        if (componentes.size() <= 1) {
            muestraResultado(encabezadoContingencia()
                    + "\nEstado previo: 1 componente conexo."
                    + "\nLa red ya se encuentra conexa (1 componente) "
                    + "y no requiere enlaces de contingencia.");
            return;
        }

        int componentesIniciales = componentes.size();
        ArrayList<ArrayList<Vertice>> distribucionInicial = componentes;
        ArrayList<String> enlaces = new ArrayList<>();

        while (componentes.size() > 1) {
            Vertice[] par = buscaParMinimo(componentes);
            if (par == null) {
                break;
            }

            Arista respaldo = new Arista(par[0], par[1], COLOR_CONTINGENCIA);
            respaldo.setContingencia(true);
            aristas.add(respaldo);
            enlaces.add(par[0].getNombreV() + " <---> "
                    + par[1].getNombreV() + " [Respaldo]");
            componentes = hallaComponentesConexos(vertices, aristas);
        }

        actualizaInformacionGrafo();

        ArrayList<Vertice> puntosCriticos = hallaPuntos(vertices, aristas);
        resaltaPuntos(puntosCriticos);
        panelGrafo.repaint();

        StringBuilder reporte = new StringBuilder(encabezadoContingencia())
                .append("\nEstado previo: red fragmentada en ")
                .append(componentesIniciales)
                .append(" componentes aislados.")
                .append("\n")
                .append(EstadoConectividad.muestraComponentes(distribucionInicial))
                .append("\nEnlaces de contingencia creados (")
                .append(enlaces.size())
                .append("):");

        for (int i = 0; i < enlaces.size(); i++) {
            reporte.append("\n  ").append(i + 1).append(". ").append(enlaces.get(i));
        }

        ArrayList<ArrayList<Vertice>> componentesFinales
                = hallaComponentesConexos(vertices, aristas);

        if (componentesFinales.size() == 1) {
            reporte.append("\n\nEstado final: Conexa (1 componente).");
        } else {
            reporte.append("\n\nEstado final: Disconexa (")
                    .append(componentesFinales.size())
                    .append(" componentes).");
        }

        if (!puntosCriticos.isEmpty()) {
            reporte.append("\nPuntos críticos resaltados: ")
                    .append(EstadoConectividad.nombresVertices(puntosCriticos))
                    .append(".");
        }

        muestraResultado(reporte.toString());
    }

    private String encabezadoContingencia() {
        return "PLAN DE CONTINGENCIA\n" + METODO_CONTINGENCIA;
    }

    private Vertice[] buscaParMinimo(ArrayList<ArrayList<Vertice>> componentes) {
        ArrayList<Vertice> base = filtraCriticos(componentes.get(0));
        Vertice[] mejor = null;
        double menor = Double.MAX_VALUE;

        for (int i = 1; i < componentes.size(); i++) {
            ArrayList<Vertice> candidatos = filtraCriticos(componentes.get(i));
            for (Vertice u : base) {
                for (Vertice v : candidatos) {
                    double dx = u.getX() - v.getX();
                    double dy = u.getY() - v.getY();
                    double distancia = Math.hypot(dx, dy);
                    if (distancia < menor) {
                        menor = distancia;
                        mejor = new Vertice[]{u, v};
                    }
                }
            }
        }

        return mejor;
    }

    private ArrayList<Vertice> filtraCriticos(ArrayList<Vertice> componente) {
        ArrayList<Vertice> criticos = new ArrayList<>();
        for (Vertice v : componente) {
            if ("Router".equals(v.getTipoDispositivo())
                    || "Servidor".equals(v.getTipoDispositivo())) {
                criticos.add(v);
            }
        }
        return criticos.isEmpty() ? new ArrayList<>(componente) : criticos;
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(JFrameGrafosConexosPuntosPuentes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JFrameGrafosConexosPuntosPuentes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JFrameGrafosConexosPuntosPuentes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JFrameGrafosConexosPuntosPuentes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JFrameGrafosConexosPuntosPuentes().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jB_cargarEjemplo;
    private javax.swing.JButton jB_conexo;
    private javax.swing.JButton jB_contingencia;
    private javax.swing.JButton jB_diagnostico;
    private javax.swing.JButton jB_puentes;
    private javax.swing.JButton jB_puntos;
    private javax.swing.JButton jB_reiniciaG;
    private javax.swing.JButton jB_simularFallo;
    private javax.swing.JLabel jL_aristas;
    private javax.swing.JLabel jL_eliminaA;
    private javax.swing.JLabel jL_eliminaV;
    private javax.swing.JLabel jL_mover;
    private javax.swing.JLabel jL_vertices;
    private javax.swing.JPanel jP_algoritmos;
    private javax.swing.JPanel jP_grafo;
    private javax.swing.JPanel jP_grafoBase;
    private javax.swing.JPanel jP_instrucciones;
    private javax.swing.JScrollPane jSP_adyacencia;
    private javax.swing.JScrollPane jSP_incidencia;
    private javax.swing.JScrollPane jSP_listasAdyacencia;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTA_adyacencia;
    private javax.swing.JTextArea jTA_definicion;
    private javax.swing.JTextArea jTA_incidencia;
    private javax.swing.JTextArea jTA_listasAdyacencia;
    private javax.swing.JTextArea jTA_resultados;
    private javax.swing.JScrollPane panel_1;
    // End of variables declaration//GEN-END:variables
}
