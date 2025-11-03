/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaz;

import analizador.*;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;

/**
 *
 * @author ludwi
 */

public class VentanaPrincipal extends JFrame {
    private JTextPane areaTexto;
    private JLabel etiquetaPosicion;
    private JTextField campoBusqueda;
    private JTextArea areaResultadoBusqueda;
    private JTabbedPane panelReportes;
    private JTextArea areaConsola;    
    private List<Token> tokens;
    private List<ErrorLexico> erroresLexicos;
    
    public VentanaPrincipal() {
        configurarVentana();
        inicializarComponentes();
    }
    
    private void configurarVentana() {
        setTitle("Analizador Léxico y Sintáctico - Proyecto 2");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panelPrincipal.add(crearPanelSuperior(), BorderLayout.NORTH);
        panelPrincipal.add(crearPanelCentral(), BorderLayout.CENTER);
        panelPrincipal.add(crearPanelInferior(), BorderLayout.SOUTH);
        
        add(panelPrincipal);
    }
    
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton btnCargar = new JButton("Cargar Archivo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnAnalizar = new JButton("Analizar");
        JButton btnLimpiar = new JButton("Limpiar");
        
        btnCargar.addActionListener(e -> cargarArchivo());
        btnGuardar.addActionListener(e -> guardarArchivo());
        btnAnalizar.addActionListener(e -> analizar());
        btnLimpiar.addActionListener(e -> limpiar());
        
        panel.add(btnCargar);
        panel.add(btnGuardar);
        panel.add(btnAnalizar);
        panel.add(btnLimpiar);
        
        return panel;
    }
    
    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(crearPanelEditor());
        splitPane.setRightComponent(crearPanelReportes());
        splitPane.setDividerLocation(500);
        
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelEditor() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Editor"));
        
        areaTexto = new JTextPane();
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        areaTexto.addCaretListener(e -> actualizarPosicion());
        
        areaTexto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                resaltarSintaxis();
            }
        });
        
        JScrollPane scroll = new JScrollPane(areaTexto);
        panel.add(scroll, BorderLayout.CENTER);
        
        etiquetaPosicion = new JLabel("Línea: 1, Columna: 1");
        panel.add(etiquetaPosicion, BorderLayout.SOUTH);
        
        JPanel panelBusqueda = new JPanel(new BorderLayout(5, 5));
        panelBusqueda.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        campoBusqueda = new JTextField();
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarTexto());
        
        panelBusqueda.add(new JLabel("Buscar:"), BorderLayout.WEST);
        panelBusqueda.add(campoBusqueda, BorderLayout.CENTER);
        panelBusqueda.add(btnBuscar, BorderLayout.EAST);
        
        areaResultadoBusqueda = new JTextArea(3, 0);
        areaResultadoBusqueda.setEditable(false);
        areaResultadoBusqueda.setLineWrap(true);
        JScrollPane scrollBusqueda = new JScrollPane(areaResultadoBusqueda);
        
        JPanel panelBusquedaCompleto = new JPanel(new BorderLayout());
        panelBusquedaCompleto.add(panelBusqueda, BorderLayout.NORTH);
        panelBusquedaCompleto.add(scrollBusqueda, BorderLayout.CENTER);
        
        panel.add(panelBusquedaCompleto, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Reportes"));
        
        panelReportes = new JTabbedPane();
        panel.add(panelReportes, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Consola"));
        
        areaConsola = new JTextArea(8, 0);
        areaConsola.setEditable(false);
        areaConsola.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(areaConsola);
        
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void actualizarPosicion() {
        try {
            int pos = areaTexto.getCaretPosition();
            int linea = areaTexto.getDocument().getDefaultRootElement().getElementIndex(pos) + 1;
            int columna = pos - areaTexto.getDocument().getDefaultRootElement()
                    .getElement(linea - 1).getStartOffset() + 1;
            etiquetaPosicion.setText("Línea: " + linea + ", Columna: " + columna);
        } catch (Exception e) {
            etiquetaPosicion.setText("Línea: 1, Columna: 1");
        }
    }
    
    private void resaltarSintaxis() {
        String texto = areaTexto.getText();
        StyledDocument doc = areaTexto.getStyledDocument();
        
        Style estiloDefecto = StyleContext.getDefaultStyleContext()
                .getStyle(StyleContext.DEFAULT_STYLE);
        doc.setCharacterAttributes(0, doc.getLength(), estiloDefecto, true);
        
        try {
            AnalizadorLexico lexer = new AnalizadorLexico(new StringReader(texto));
            Token token;
            
            while ((token = lexer.yylex()) != null) {
                Color color = obtenerColor(token.getTipo());
                Style estilo = doc.addStyle("Estilo", null);
                StyleConstants.setForeground(estilo, color);
                
                int inicio = calcularPosicion(texto, token.getLinea(), token.getColumna());
                if (inicio >= 0 && inicio + token.getLexema().length() <= doc.getLength()) {
                    doc.setCharacterAttributes(inicio, token.getLexema().length(), estilo, false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private int calcularPosicion(String texto, int linea, int columna) {
        String[] lineas = texto.split("\n", -1);
        int posicion = 0;
        
        for (int i = 0; i < linea - 1 && i < lineas.length; i++) {
            posicion += lineas[i].length() + 1;
        }
        
        posicion += columna - 1;
        return posicion;
    }
    
    private Color obtenerColor(TipoToken tipo) {
        switch (tipo) {
            case PALABRA_RESERVADA: return Color.BLUE;
            case IDENTIFICADOR: return new Color(139, 69, 19);
            case NUMERO: return Color.GREEN;
            case DECIMAL: return Color.BLACK;
            case COMENTARIO_LINEA:
            case COMENTARIO_BLOQUE: return new Color(0, 128, 0);
            case OPERADOR: return Color.YELLOW.darker();
            case AGRUPACION: return new Color(128, 0, 128);
            case ERROR: return Color.RED;
            default: return Color.BLACK;
        }
    }
    
    private void cargarArchivo() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = fileChooser.getSelectedFile();
                BufferedReader reader = new BufferedReader(new FileReader(archivo));
                StringBuilder contenido = new StringBuilder();
                String linea;
                
                while ((linea = reader.readLine()) != null) {
                    contenido.append(linea).append("\n");
                }
                reader.close();
                
                areaTexto.setText(contenido.toString());
                resaltarSintaxis();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al cargar archivo: " + e.getMessage());
            }
        }
    }
    
    private void guardarArchivo() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = fileChooser.getSelectedFile();
                if (!archivo.getName().endsWith(".txt")) {
                    archivo = new File(archivo.getAbsolutePath() + ".txt");
                }
                
                BufferedWriter writer = new BufferedWriter(new FileWriter(archivo));
                writer.write(areaTexto.getText());
                writer.close();
                
                JOptionPane.showMessageDialog(this, "Archivo guardado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al guardar archivo: " + e.getMessage());
            }
        }
    }
    
    private void analizar() {
        String texto = areaTexto.getText();
        
        try {
            AnalizadorLexico lexer = new AnalizadorLexico(new StringReader(texto));
            Token token;
            
            while ((token = lexer.yylex()) != null) {
            }
            
            tokens = lexer.getTokens();
            erroresLexicos = lexer.getErrores();
            
            panelReportes.removeAll();
            
            generarReporteErroresLexicos();
            generarReporteTokens();
            generarReporteRecuento();
            
            if (erroresLexicos.isEmpty()) {
                AnalizadorSintactico sintactico = new AnalizadorSintactico(tokens);
                sintactico.analizar();
                
                generarReporteErroresSintacticos(sintactico.getErrores());
                generarReporteVariables(sintactico.getTablaVariables());
                
                areaConsola.setText(sintactico.getConsola());
            } else {
                areaConsola.setText("Existen errores léxicos. Corrígelos antes de continuar.");
            }
            
            panelReportes.revalidate();
            panelReportes.repaint();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en el análisis: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void generarReporteErroresLexicos() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnas = {"Símbolo", "Línea", "Columna", "Descripción"};
        Object[][] datos = new Object[erroresLexicos.size()][4];
        
        for (int i = 0; i < erroresLexicos.size(); i++) {
            ErrorLexico error = erroresLexicos.get(i);
            datos[i][0] = error.getSimbolo();
            datos[i][1] = error.getLinea();
            datos[i][2] = error.getColumna();
            datos[i][3] = error.getDescripcion();
        }
        
        JTable tabla = new JTable(datos, columnas);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        panelReportes.addTab("Errores Léxicos", panel);
    }
    
    private void generarReporteTokens() {
        JPanel panel = new JPanel(new BorderLayout());
        
        List<Token> tokensSinComentarios = new ArrayList<>();
        for (Token t : tokens) {
            if (t.getTipo() != TipoToken.COMENTARIO_LINEA && 
                t.getTipo() != TipoToken.COMENTARIO_BLOQUE) {
                tokensSinComentarios.add(t);
            }
        }
        
        String[] columnas = {"Token", "Lexema", "Línea", "Columna"};
        Object[][] datos = new Object[tokensSinComentarios.size()][4];
        
        for (int i = 0; i < tokensSinComentarios.size(); i++) {
            Token token = tokensSinComentarios.get(i);
            datos[i][0] = token.getTipo();
            datos[i][1] = token.getLexema();
            datos[i][2] = token.getLinea();
            datos[i][3] = token.getColumna();
        }
        
        JTable tabla = new JTable(datos, columnas);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        panelReportes.addTab("Tokens", panel);
    }
    
    private void generarReporteRecuento() {
        if (!erroresLexicos.isEmpty()) return;
        
        JPanel panel = new JPanel(new BorderLayout());
        
        Map<String, ConteoLexema> conteo = new HashMap<>();
        
        for (Token token : tokens) {
            if (token.getTipo() != TipoToken.COMENTARIO_LINEA && 
                token.getTipo() != TipoToken.COMENTARIO_BLOQUE) {
                
                String lexema = token.getLexema();
                if (conteo.containsKey(lexema)) {
                    conteo.get(lexema).incrementar();
                } else {
                    conteo.put(lexema, new ConteoLexema(lexema, token.getTipo(), 1));
                }
            }
        }
        
        String[] columnas = {"Lexema", "Tipo", "Cantidad"};
        Object[][] datos = new Object[conteo.size()][3];
        
        int i = 0;
        for (ConteoLexema cl : conteo.values()) {
            datos[i][0] = cl.getLexema();
            datos[i][1] = cl.getTipo();
            datos[i][2] = cl.getCantidad();
            i++;
        }
        
        JTable tabla = new JTable(datos, columnas);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        panelReportes.addTab("Recuento", panel);
    }
    
    private void generarReporteErroresSintacticos(List<ErrorSintactico> errores) {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnas = {"Línea", "Columna", "Símbolo", "Esperado", "Descripción"};
        Object[][] datos = new Object[errores.size()][5];
        
        for (int i = 0; i < errores.size(); i++) {
            ErrorSintactico error = errores.get(i);
            datos[i][0] = error.getLinea();
            datos[i][1] = error.getColumna();
            datos[i][2] = error.getSimbolo();
            datos[i][3] = error.getEsperado();
            datos[i][4] = error.getDescripcion();
        }
        
        JTable tabla = new JTable(datos, columnas);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        panelReportes.addTab("Errores Sintácticos", panel);
    }
    
    private void generarReporteVariables(Map<String, Variable> variables) {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnas = {"Nombre", "Tipo", "Valor"};
        Object[][] datos = new Object[variables.size()][3];
        
        int i = 0;
        for (Variable var : variables.values()) {
            datos[i][0] = var.getNombre();
            datos[i][1] = var.getTipo();
            datos[i][2] = var.getValorString();
            i++;
        }
        
        JTable tabla = new JTable(datos, columnas);
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        panelReportes.addTab("Variables", panel);
    }
    
    private void buscarTexto() {
        String busqueda = campoBusqueda.getText();
        String texto = areaTexto.getText();
        
        if (busqueda.isEmpty()) {
            areaResultadoBusqueda.setText("");
            return;
        }
        
        StringBuilder resultado = new StringBuilder();
        int indice = 0;
        
        while ((indice = texto.indexOf(busqueda, indice)) != -1) {
            int lineaInicio = texto.substring(0, indice).split("\n").length;
            int columnaInicio = indice - texto.lastIndexOf('\n', indice - 1);
            
            String contexto = texto.substring(
                Math.max(0, indice - 20),
                Math.min(texto.length(), indice + busqueda.length() + 20)
            );
            
            resultado.append("Línea ").append(lineaInicio)
                    .append(", Columna ").append(columnaInicio)
                    .append(": ...").append(contexto).append("...\n");
            
            indice += busqueda.length();
        }
        
        if (resultado.length() == 0) {
            resultado.append("No se encontraron coincidencias");
        }
        
        areaResultadoBusqueda.setText(resultado.toString());
    }
    
    private void limpiar() {
        areaTexto.setText("");
        areaConsola.setText("");
        areaResultadoBusqueda.setText("");
        campoBusqueda.setText("");
        panelReportes.removeAll();
        panelReportes.revalidate();
        panelReportes.repaint();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
    
    private class ConteoLexema {
        private String lexema;
        private TipoToken tipo;
        private int cantidad;
        
        public ConteoLexema(String lexema, TipoToken tipo, int cantidad) {
            this.lexema = lexema;
            this.tipo = tipo;
            this.cantidad = cantidad;
        }
        
        public void incrementar() {
            cantidad++;
        }
        
        public String getLexema() {
            return lexema;
        }
        
        public TipoToken getTipo() {
            return tipo;
        }
        
        public int getCantidad() {
            return cantidad;
        }
    }
}
